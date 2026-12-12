package adris.altoclef.compat.legacy;

/**
 * legacy 族通用宿主（altoclef-legacy.mixins.json → client[1] = "BaritoneLegacyBridgeMixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC/Baritone 引用，壳纯 JDK 可编译。
 *
 * 对应 BaritoneApi 门面的落地：AltoClef#getClientBaritone（getPrimaryBaritone /
 * getBaritoneForPlayer）、CustomGoalProcess#setGoalAndPath、PathingBehavior 的
 * isPathing/isSafeToCancel/requestPause/forceCancel/cancelEverything、
 * BuilderProcess 的 build/clearArea/onLostControl 与字段栈（fieldBuilder/fieldGoal 保存-恢复）、
 * baritone.altoclef.AltoClefSettings.getInstance() 的 avoidBlockBreak/avoidBlockPlace/
 * getForceSaveToolPredicates/canWalkOnEndPortal/configurePlaceBucketButDontFall。
 * 根工程对应 mixins：MixinLocalPlayer、PlayerCollidesWithEntityMixin、EntityAccessor、
 * ClientConnectionAccessor、PortalManagerAccessor 等 accessor/invoker 族也归本宿主桥接。
 *
 * 放行：无节点段，legacy 同族通用放行；1.21.1~1.21.11 七个节点共用同一份桥接实现，
 * 字段签名差异由各节点分片内的反射兜底处理，不在这里体现。
 */
public final class BaritoneLegacyBridgeMixin {

    private BaritoneLegacyBridgeMixin() {
    }
}
