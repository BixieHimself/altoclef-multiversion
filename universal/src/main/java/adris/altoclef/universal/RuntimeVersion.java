package adris.altoclef.universal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 运行期版本探测：把 Fabric Loader 报告的 minecraft 版本串归一化到 10 个已知节点之一。
 *
 * 只依赖 JDK。Fabric Loader 通过反射访问（{@code net.fabricmc.loader.api.FabricLoader}），
 * 这样壳 jar 不需要把 fabric-loader 打进去，也不会被 loom remap。
 *
 * 口径（与根 settings.gradle.kts / root.gradle.kts 的 10 节点一一对应）：
 *   legacy = 1.21.1 / 1.21.3 / 1.21.4 / 1.21.5 / 1.21.8 / 1.21.10 / 1.21.11，Java 21；
 *   modern = 26.1 / 26.2 / 26.3，Java 25。
 *   1.21.11 虽是 mojmap 节点，但仍是 legacy（loom-remap + Java 21），绝不可按 mapping 判族。
 *
 * 「复用邻近产物」：版本串无法精确命中节点时（例如 1.21.1+build.12、1.21.4-rc1、
 * 26.3+mc.123），按下面 NEIGHBOR_RULES 收敛到同一发布线的已知节点，并设置
 * {@link #reusedNeighbor()} = true 与 {@link #note()}，日志与错误里显式打印，绝不静默猜。
 * 落在规则之外（例如 1.20.4、27.0、无法解析的串）直接抛错，不降级。
 */
public final class RuntimeVersion {

    public enum Node {
        V1_21_1("1.21.1", Group.LEGACY, 21, 12101),
        V1_21_3("1.21.3", Group.LEGACY, 21, 12103),
        V1_21_4("1.21.4", Group.LEGACY, 21, 12104),
        V1_21_5("1.21.5", Group.LEGACY, 21, 12105),
        V1_21_8("1.21.8", Group.LEGACY, 21, 12108),
        V1_21_10("1.21.10", Group.LEGACY, 21, 12110),
        V1_21_11("1.21.11", Group.LEGACY, 21, 12111),
        V26_1("26.1", Group.MODERN, 25, 26010),
        V26_2("26.2", Group.MODERN, 25, 26020),
        V26_3("26.3", Group.MODERN, 25, 26030);

        private final String id;
        private final Group group;
        private final int javaTarget;
        private final int nodeVersion;

        Node(String id, Group group, int javaTarget, int nodeVersion) {
            this.id = id;
            this.group = group;
            this.javaTarget = javaTarget;
            this.nodeVersion = nodeVersion;
        }

        public String id() {
            return id;
        }

        public Group group() {
            return group;
        }

        /** class major 目标：legacy=65（Java 21），modern=69（Java 25）。 */
        public int javaTarget() {
            return javaTarget;
        }

        /** 同 {@link #javaTarget()}，以 class major 表述，供错误信息使用。 */
        public int javaTargetMajor() {
            return javaTarget;
        }

        /** 数值化节点号，供比较与排序（12101 < 12111 < 26010）。 */
        public int nodeVersion() {
            return nodeVersion;
        }

        public String adapterEntry() {
            return "adapters/altoclef-adapter-" + id + ".jar";
        }

        public String extractDirName() {
            return id;
        }

        public static Node of(String id) {
            for (Node n : values()) {
                if (n.id.equals(id)) {
                    return n;
                }
            }
            throw new IllegalArgumentException("未知 AltoClef 节点: " + id);
        }
    }

    public enum Group {
        LEGACY("legacy"),
        MODERN("modern");

        private final String id;

        Group(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }

    /** 精确命中时为空；收敛到邻近节点时给出人话说明。 */
    private final String note;
    private final boolean reusedNeighbor;
    private final Node node;
    private final String rawVersion;

    private RuntimeVersion(Node node, String rawVersion, boolean reusedNeighbor, String note) {
        this.node = node;
        this.rawVersion = rawVersion;
        this.reusedNeighbor = reusedNeighbor;
        this.note = note;
    }

    public Node node() {
        return node;
    }

    public Group group() {
        return node.group();
    }

    public int javaTarget() {
        return node.javaTarget();
    }

    /** 同 {@link #javaTarget()}，以 class major 表述（65/69），供错误信息与启动闸门使用。 */
    public int javaTargetMajor() {
        return node.javaTargetMajor();
    }

    public int nodeVersion() {
        return node.nodeVersion();
    }

    public String rawVersion() {
        return rawVersion;
    }

    public boolean reusedNeighbor() {
        return reusedNeighbor;
    }

    public String note() {
        return note;
    }

    /**
     * 从 Fabric Loader 读取 minecraft 容器版本串。
     * 等价代码：FabricLoader.getInstance().getModContainer("minecraft")
     *     .map(ModContainer::getMetadata).map(ModMetadata::getVersion).map(Versioning::getFriendlyString)
     * 全部反射完成，失败时抛携带原始原因的 IllegalStateException（不静默回退到系统属性）。
     */
    public static String readMinecraftVersionString() {
        try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object instance = loader.getMethod("getInstance").invoke(null);
            Optional<?> container = (Optional<?>) loader.getMethod("getModContainer", String.class)
                    .invoke(instance, "minecraft");
            if (container == null || container.isEmpty()) {
                throw new IllegalStateException(
                        "Fabric Loader 中找不到 id=minecraft 的 ModContainer；确认运行在 Fabric 且 minecraft 已注册。");
            }
            Object meta = container.get().getClass().getMethod("getMetadata").invoke(container.get());
            Object ver = meta.getClass().getMethod("getVersion").invoke(meta);
            try {
                return (String) ver.getClass().getMethod("getFriendlyString").invoke(ver);
            } catch (NoSuchMethodException ignored) {
                // 老 Loader 的 Version 只有 toString()，语义等价（待实机验证各 Loader 档位）。
                return String.valueOf(ver);
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException(
                    "无法通过 Fabric Loader 读取 minecraft 版本（反射 FabricLoader.getModContainer(\"minecraft\") 失败）："
                            + e, e);
        }
    }

    /** 便捷入口：读版本 + 解析节点。 */
    public static RuntimeVersion detect() {
        return parse(readMinecraftVersionString());
    }

    /**
     * 归一化 + 匹配。规则顺序：精确 -> 去构建元数据/后缀 -> 发布线前缀收敛 -> 拒绝。
     */
    public static RuntimeVersion parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("minecraft 版本串为空，拒绝启动 AltoClef 通用壳。");
        }
        String trimmed = raw.trim();
        String normalized = normalize(trimmed);

        // 1) 精确命中
        for (Node n : Node.values()) {
            if (n.id().equals(normalized)) {
                return new RuntimeVersion(n, trimmed, false, null);
            }
        }

        // 2) 已知邻近收敛（同一发布线，ABI 兼容假设；显式标注复用）
        Node neighbor = converge(normalized);
        if (neighbor != null) {
            String note = "minecraft " + trimmed + " 无精确节点，复用邻近节点 " + neighbor.id()
                    + " 的产物（" + neighbor.group().id() + " / Java " + neighbor.javaTarget()
                    + "）；若出现 NoSuchMethodError / LinkageError 请改用精确版本 " + neighbor.id();
            return new RuntimeVersion(neighbor, trimmed, true, note);
        }

        // 3) 规则外版本：失败关闭，不猜
        List<String> known = new ArrayList<>();
        for (Node n : Node.values()) {
            known.add(n.id());
        }
        throw new IllegalArgumentException(
                "minecraft " + trimmed + "（归一化=" + normalized + "）不在 AltoClef 支持的 10 节点内 "
                        + known + "，且无安全的邻近收敛规则；拒绝加载任何分片。");
    }

    /**
     * 去掉 +build、-rc/-pre/-snapshot/.x 尾段等噪声，只留 x.y[.z] 主版本。
     * 例："1.21.1+build.12" -> "1.21.1"；"26.3-rc1" -> "26.3"；"1.21.4" -> "1.21.4"。
     */
    static String normalize(String s) {
        String v = s.toLowerCase(Locale.ROOT).trim();
        int cut = v.length();
        for (String marker : new String[]{"+", "-", " "}) {
            int i = v.indexOf(marker);
            if (i >= 0) {
                cut = Math.min(cut, i);
            }
        }
        v = v.substring(0, cut);
        // "1.21" 这类两段串保留原样，交给 converge 处理（不擅自补 .0）。
        return v;
    }

    /**
     * 邻近收敛表。只覆盖「同一发布线、ABI 由 Mojang 在该线内保持」的已知情况；
     * 跨线（1.21.5 -> 1.21.8）、跨族（1.21.11 -> 26.1）一律不收敛。
     * 待 Runner 实测：各发布线内 patch 级复用的实际兼容性（尤其 26.1.x -> 26.1 节点）。
     */
    private static Node converge(String normalized) {
        switch (normalized) {
            case "1.21":
            case "1.21.0":
                return Node.V1_21_1; // 1.21.0/1.21.1 同 ABI 线，官方 Baritone 分支即 "1.21.1"
            case "1.21.2":
                return Node.V1_21_3; // 1.21.2/1.21.3 同线（Baritone v1.12.0 声明 1.21.2 and 1.21.3）
            case "1.21.6":
            case "1.21.7":
                return Node.V1_21_5; // 1.21.5~1.21.8 线内向下取已构建节点；待实机验证
            case "1.21.9":
                return Node.V1_21_10;
            case "26.1.0":
            case "26.1.1":
            case "26.1.2":
                return Node.V26_1; // lock 中 26.1 节点 expected_mc=26.1.2
            case "26.0":
                return null; // 跨大版本，拒绝
            default:
                return null;
        }
    }

    @Override
    public String toString() {
        return "RuntimeVersion{node=" + node.id() + ", group=" + group().id()
                + ", javaTarget=" + javaTarget() + ", nodeVersion=" + nodeVersion()
                + ", raw=" + rawVersion + (reusedNeighbor ? ", 复用邻近产物" : "") + "}";
    }
}
