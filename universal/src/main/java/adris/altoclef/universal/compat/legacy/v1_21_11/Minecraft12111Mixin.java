package adris.altoclef.compat.legacy.v1_21_11;

/**
 * legacy / 节点 1.21.11 专属宿主（altoclef-legacy.mixins.json → "v1_21_11.Minecraft12111Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK（Java 21 / major 65）编译。
 *
 * 关键口径：1.21.11 是 mojmap 节点（manifest mapping=mojmap，loom-remap + remapJar），
 * 但 RuntimeVersion.Node.V1_21_11.group() == LEGACY 且 javaTarget == 21，
 * 因此本类位于 compat.legacy 而非 compat.modern，由 altoclef-legacy.mixins.json 列出的
 * 是 "v1_21_11.Minecraft12111Mixin"，getRefMapperConfig() 仍返回 altoclef-legacy.refmap.json。
 * 任何「mojmap ⇒ modern」的推断都会让本宿主被 modern config 拒绝（包前缀不符）且
 * legacy config 找不到类，属于必须避免的误判。
 *
 * 放行：nodeSegmentOf 得到 "v1_21_11"，与 Node.V1_21_11.name() 忽略大小写相等 → 放行；
 * 在 1.21.10 或 26.x 上均精确拒绝。Baritone 1.17.0。
 */
public final class Minecraft12111Mixin {

    private Minecraft12111Mixin() {
    }
}
