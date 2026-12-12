package adris.altoclef.compat.modern.v26_3;

/**
 * modern / 节点 26.3 专属宿主（altoclef-modern.mixins.json → "v26_3.Minecraft263Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无 @Mixin、无 @Inject/@Redirect/@ModifyVariable、无注入描述符、不引用任何 MC 类型；
 * 壳以 Java 21 编译，本宿主只是给 VersionMixinPlugin 一个可判定的类名字符串。
 *
 * 放行：nodeSegmentOf 得到 "v26_3"，与 Node.V26_3.name()（"V26_3"）忽略大小写相等 → 放行；
 * 在 26.1/26.2 与全部 legacy 节点（含 mojmap 的 1.21.11）上精确拒绝。
 * 本节点 mojmap、非 remap loom、javaTarget=25（major 69），需 Java 25 JVM 启动壳；
 * Baritone 1.20.0 self_build 且上游自带 AltoClef hooks（upstreamHooks=true），
 * 因此本宿主的真实注入点需与上游 hooks 去重，避免重复 @Inject 造成双触发。
 *
 * 26.3 大分叉点（以下五处是 26.3 相对 26.1/26.2 与 legacy 的主要断裂面，
 * 真实方法名/描述符由分片 preprocessor 按节点展开，壳不写死任何签名）：
 *
 *  1) ClientUIMixin 的 extractRenderState —— 渲染从「即时读字段」改为提取不可变 RenderState，
 *     原 @Inject 在 render() 里读玩家状态的做法失效；需改为挂钩 extractRenderState(...)
 *     把 AltoClef HUD 数据写进 state，再由 draw 阶段消费。对应 TextApi.setHudLines /
 *     isHudEnabled 的落地路径。
 *  2) LoadChunkMixin 的 replaceWithPacketData / drop —— 区块加载路径改为
 *     replaceWithPacketData(...) 且带 drop 语义，旧「加载完成后发 ChunkLoadEvent」的注入点
 *     可能拿不到已就绪的 chunk；分片需在 replaceWithPacketData 之后（而非之前）emit
 *     EventApi.Events.CHUNK_LOAD，否则 WorldApi.ensureChunkLoaded 会假阳性。
 *  3) WorldBlockModifiedMixin 的 setBlocksDirty —— 方块变更通知从逐格 markDirty 收敛为
 *     setBlocksDirty(...) 批量提交，BlockModifiedByPlayerMixin / BlockPlaceEvent 的判定
 *     要改挂批量入口，否则 DestroyBlockTask / PlaceBlockTask 的状态回读会滞后一帧以上。
 *  4) ClientOpenScreenMixin 的 setScreenAndShow —— setScreen 被 setScreenAndShow 取代且
 *     显示与设置分离，StorageHelper.isChestOpen/closeScreen 与 InventoryApi.isOpen/
 *     closeContainer 必须挂新入口， SLOT/容器快照在 show 之前可能尚未同步。
 *  5) GameOverlayMixin 的 Hud 目标 —— HUD 注入目标从旧 InGameHud 换到 Hud 且绘制走
 *     RenderState + DrawContext 新签名，旧 draw(...) 注入点直接 NoSuchMethodError；
 *     本节点须由分片重新解析目标类与方法描述符，壳侧只保留 TextApi 的纯数据契约。
 *
 * 上述五点任一在实机未对上，表现为 mixin apply 失败（defaultRequire=1 直接崩）而非静默失效，
 * 属于必须在 26.3 真机上逐项验证的项。
 */
public final class Minecraft263Mixin {

    private Minecraft263Mixin() {
    }
}
