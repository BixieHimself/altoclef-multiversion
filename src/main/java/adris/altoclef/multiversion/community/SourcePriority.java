package adris.altoclef.multiversion.community;

/**
 * 来源优先级：整合 Belfegor 的 source priority 口径。
 *
 * Belfegor ARCHITECTURE.md 的优先级链：
 *   已在库存 → 恢复光标 → 附近掉落 → 已编目潜影盒 → 已知容器 → 采集/挖矿 → 合成/熔炼 → 失败/游走
 * 设计原则："不重复工作；优先已知存储；保持库存事务安全；只有存储没有才去采集/合成。"
 *
 * 本类把这条链固化为可查询的权重表供 SourceResolver 打分使用；
 * 不搬它的任务树、UI、AI advisor、战斗/建造链。许可证未逐字核实，按 UNVERIFIED 独立重写。
 */
public final class SourcePriority {

    public enum Stage {
        ALREADY_IN_INVENTORY(0),
        CURSOR_RECOVERY(1),
        NEARBY_DROPS(2),
        CATALOGUED_SHULKER(3),
        KNOWN_CONTAINER(4),
        GATHER_OR_MINE(5),
        SMELT_OR_DIGEST(6),
        CRAFT_PREREQUISITE(7),
        ENTITY_DROP(8),
        STRUCTURE_LOOT(9),
        STRUCTURE_BLOCK(10),
        FAIL_OR_WANDER(99);

        public final int rank;

        Stage(int rank) {
            this.rank = rank;
        }
    }

    private SourcePriority() {
    }

    /** 把阶段序号映射成可加进 score 的惩罚；破坏性来源额外加罚，保证"宁可漏采不误挖"。 */
    public static double penalty(Stage stage, boolean destructive) {
        if (stage == null) return 100.0;
        double base = stage.rank * 0.35;
        if (destructive) base += 50.0;
        return base;
    }
}
