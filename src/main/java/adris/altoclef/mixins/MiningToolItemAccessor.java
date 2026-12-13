package adris.altoclef.mixins;

/*
 * 1.16.5 及更早的 MiningToolItem.effectiveBlocks 访问器。
 * 1.21.2+ Yarn 已删除 net.minecraft.item.MiningToolItem，故本类在全部 10 个目标节点上
 * 不产生任何 @Mixin / MC 引用；从 altoclef.mixins.json 移除登记后仅保留为一个空接口，
 * 避免 preprocessor 产出只有 package 行的空文件被 javac 21 判为 compact source file。
 *
 * ItemHelper 里对它的引用位于 MC <= 11605 的非生效宏分支内（未展开），无编译期依赖。
 */
public interface MiningToolItemAccessor {
}
