package adris.altoclef.multiversion.community;

/**
 * 来源优先级：整合 Belfegor 的 source priority 口径中本仓真正落地的部分。
 *
 * Belfegor ARCHITECTURE.md 的优先级链（已有库存 → 光标 → 掉落 → 潜影盒 → 容器 →
 * 采集/挖矿 → 合成/熔炼 → 失败/游走），本仓落地为"优先已知存储、破坏性来源重罚"。
 * 阶段次序与 AcquisitionPlan.SourceKind 的默认优先级一致，避免与 score() 的 ordinal 项反向拉扯。
 *
 * 许可证未逐字核实，按 UNVERIFIED 独立重写。
 */
public final class SourcePriority {

    public enum Stage {
        ALREADY_IN_INVENTORY(0),
        ENTITY_DROP(1),
        STRUCTURE_LOOT(2),
        CRAFT_PREREQUISITE(3),
        STRUCTURE_BLOCK(4),
        GATHER_OR_MINE(5),
        FAIL_OR_WANDER(6);

        public final int rank;

        Stage(int rank) {
            this.rank = rank;
        }
    }

    private SourcePriority() {
    }

    /** 阶段惩罚，叠在 AcquisitionPlan.Source.score() 之上；破坏性重罚由 score() 自己处理。 */
    public static double penalty(Stage stage) {
        return (stage == null ? Stage.FAIL_OR_WANDER.rank : stage.rank) * 0.35;
    }
}
