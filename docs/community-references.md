# 社区成果引用清单

> 本仓作为「整合者」的角色定位：核心不写死内容，算法与机制尽量采用社区已验证的实现思路。
> 每条引用都标明许可证分组、采用的具体机制、明确不采用的部分、落地类与出处。
> 由 `CommunityReferences.java` 生成，`verify-community.sh` 逐条校验。

许可证分组：`COMPATIBLE`（MIT/Apache-2.0/CC0）｜`WEAK_COPYLEFT`（LGPL，只采机制、独立重写）｜
`STRONG_COPYLEFT`（GPL，仅构建期工具、不进交付 jar）｜`UNVERIFIED`（未逐字核实，按最保守口径）。

共 **21** 条引用。

> 注：世界扫描/缓存由**既有 Baritone 依赖**直接提供（`IWorldScanner` / `CachedWorld` /
> `MineProcess`），本仓不写第二套扫描器，只消费统一结果事件；相关条目仅登记复用事实。

## 1. AE2CraftingPlanImprove (Circulate233, 上游 AE2-Supergiant)
- 许可证：LGPL-3.0 (AE2 系)（WEAK_COPYLEFT）
- 采用：图建模 + Tarjan SCC 求解递归配方 + 分支 memo；43s→80ms→<20ms 的重复模拟消除
- 不采用：AE2 CPU / Pattern Provider / ME 网络实体模型；不复制源码
- 落地：`SccSolver`
- 出处：https://github.com/Circulate233/AE2CraftingPlanImprove

## 2. Applied Energistics 2 (autocrafting)
- 许可证：LGPL-3.0（WEAK_COPYLEFT）
- 采用：递归配方不可由朴素展开处理、需显式 SCC 判定的问题定义
- 不采用：ME 系统、样板、CPU 等全部游戏内容；不复制源码
- 落地：`SccSolver`
- 出处：https://guide.appliedenergistics.org/26.1/ae2-mechanics/autocrafting

## 3. Just Enough Calculation (towdium)
- 许可证：MIT (JEC 系)（COMPATIBLE）
- 采用：multiplier=ceil(req/out)=(B+A-1)/B、合并与缩放、1000 步硬上限、 STEPS 贪心重排与死胡同逆序回退、Σceil(n/64) 槽位估算
- 不采用：GUI、数学计算器、配方库分组与导入导出
- 落地：`CostLedger`
- 出处：https://wiki.3facfe.com/justenoughcalculation

## 4. EMI (Emi)
- 许可证：MIT（COMPATIBLE）
- 采用：配方树展开到基础资源：跟随产物所属 mod 的配方、优先 crafting table、 不跟随循环/选矿/存储块解包、标签仅当全体成员都需合成才解析、催化剂只计一次
- 不采用：渲染、书签、配方填充按钮、屏幕与按键
- 落地：`RecipeTreePolicy`
- 出处：https://modrinth.com/mod/emi

## 5. minecraft-recipe-graph (Jacob-Lasky)
- 许可证：开源仓库（许可证未逐字核实）（UNVERIFIED）
- 采用：按已有库存剪枝、矿石终止（矿是去挖不是去合成）、维度 .mca 作为可到达性证据、 分层 build/plan/have 三阶段
- 不采用：AE2 存档解析 Python 实现、HTML 视图
- 落地：`StockPruner`
- 出处：https://github.com/Jacob-Lasky/minecraft-recipe-graph

## 6. Belfegor (whitepaper / ARCHITECTURE / COMMANDS)
- 许可证：文档公开（UNVERIFIED）
- 采用：@get 依赖树、来源优先级（已有库存→光标→掉落→潜影盒→容器→采集→合成）、 输出数量复核、@craftaudit 机械式实证、任务树可恢复
- 不采用：UI、AI advisor、战斗/建造链、持久化 memory 文件
- 落地：`SourcePriority`
- 出处：Belfegor whitepaper / ARCHITECTURE.md / COMMANDS.md

## 7. EternalExchange (aliyounes)
- 许可证：非自由许可证（站点声明）（UNVERIFIED）
- 采用：世界加载时遍历全配方图为所有物品定价的思路
- 不采用：等价交换玩法与全部游戏内容
- 落地：`RecipeTreePolicy`
- 出处：https://aliyounes.dev/work/eternal-exchange

## 8. Baritone (cabaletta) FasterWorldScanner / CachedWorld / MineProcess
- 许可证：LGPL-3.0 (以仓库 LICENSE 为准)（WEAK_COPYLEFT）
- 采用：既有依赖直接提供 IWorldScanner.scanChunkRadius / repack / CachedWorld / MineProcess （调色板 boolean[] O(1)、2-bit 分类、x>>9 换算、prune、过期、 blacklist/GoalComposite）；本仓不再写扫描规划类，只消费统一结果事件
- 不采用：A* 寻路执行、破坏/放置方块、渲染；本仓不再写第二套扫描规划类；不复制源码
- 落地：`(既有 Baritone 依赖)`
- 出处：https://deepwiki.com/cabaletta/baritone/7.3-block-filtering-and-searching

## 9. Baritone Pathing features
- 许可证：LGPL-3.0 (以仓库 LICENSE 为准)（WEAK_COPYLEFT）
- 采用：既有 Baritone 依赖提供的增量代价回退选段、0.01 tick 最小改进重传播阈值、 回溯代价偏好、blockBreakAdditionalPenalty 与 blocksToAvoidBreaking 口径
- 不采用：路径执行器本体；本层只引用其结论做来源打分，不实现寻路；不复制源码
- 落地：`(既有 Baritone 依赖)`
- 出处：Baritone Pathing features 文档

## 10. Wurst Search (ChunkSearcherCoordinator)
- 许可证：GPL-3.0 (Wurst 系)（STRONG_COPYLEFT）
- 采用：仅作机制对照：每区块搜索器 + 线程池增量替换、只读客户端已加载区块不额外发包； 该能力已由既有 Baritone 依赖覆盖，本仓不落地实现
- 不采用：渲染高亮、客户端模块体系；不落地实现；任何源码复制
- 落地：`(不落地：Baritone 已覆盖)`
- 出处：https://github.com/Wurst-Imperium/Wurst7 (Search / ChunkSearcherCoordinator)

## 11. Protected Structures / Structure Protection (SighFye)
- 许可证：未逐字核实（UNVERIFIED）
- 采用：StructureStart.placeInChunk 时给每个实际生成方块打结构 ID、逐区块 compact bitmap 直接查表、 无 tick handler 无世界扫描、安装前已生成结构不可追溯
- 不采用：保护/拦截玩家破坏的玩法逻辑、Mod Menu 配置屏
- 落地：`ProvenanceBitmap`
- 出处：https://mineuniverse.net/mod/protected-structures

## 12. Structural Safety (CurseForge)
- 许可证：未逐字核实（UNVERIFIED）
- 采用：按结构 ID 通配符配置、审计日志行格式、服务端-only 模式用原版包交互
- 不采用：冒险模式临时提权、传送逃生指令
- 落地：`ProvenanceBitmap`
- 出处：https://www.curseforge.com/minecraft/mc-mods/structural-safety

## 13. Servux (sakura-ryoko) + MiniHUD HudDataManager
- 许可证：LGPL-3.0 (masa 系)（WEAK_COPYLEFT）
- 采用：协议版本握手与 METADATA_REQUEST、五通道与版本号、PacketSplitter 分片上限 （S2C 1,048,571/64MB、C2S 32,762/16MB）、ReadingSession 会话、 MAX_FAILURES=4 注销、结构框 30 秒过期、缓存 50ms 刷新/2.5s 超时/每 tick 5 次限速
- 不采用：Litematica 粘贴、投影文件、权限节点、任何源码复制
- 落地：`ServuxWire`
- 出处：https://deepwiki.com/sakura-ryoko/servux/5-network-communication

## 14. Where Is It (JackFred2)
- 许可证：LGPL-3.0-only（WEAK_COPYLEFT）
- 采用：SearchInvoker.EVENT 多发起者、canSend 能力位、id=-1 通用通道、10 秒配对清理、 NestedItemStackSearcher / BlockSearcher / ConnectedBlocksGrabber / Criterion.Type、 纯服务端时裸客户端用 /whereis
- 不采用：按键 Y、赭石色渲染、YACL 配置屏、任何源码复制
- 落地：`SearchApiShape`
- 出处：https://github.com/JackFred2/WhereIsIt

## 15. Fabric API fabric-recipe-api-v1 / RecipeSynchronization
- 许可证：Apache-2.0（COMPATIBLE）
- 采用：1.21.2+ 原版不再全量下发配方，opt-in 同步 API 才是可信配方 ID 来源； RecipeSynchronization.synchronizeRecipeSerializer / getSynchronizedRecipes
- 不采用：自定义配方类型与工作站点的实现内容
- 落地：`ServuxWire`
- 出处：https://docs.fabricmc.net/zh_cn/develop/custom-recipe-types

## 16. ViaVersion Recipe Fix (yuna0x0)
- 许可证：MIT（COMPATIBLE）
- 采用：fabric:recipe_sync 在 1.21.10+ 的跨协议兼容边界：非原生协议客户端必须跳过该包
- 不采用：ViaVersion API 集成与服务端拦截逻辑源码
- 落地：`ServuxWire`
- 出处：https://modrinth.com/mod/viaversion-recipe-fix

## 17. Minecraft Wiki 战利品表格式
- 许可证：CC BY-NC-SA 3.0 (文档)（UNVERIFIED）
- 采用：alternatives 取首个成功 / group 全取 / sequence 遇失败即止、tag expand、 loot_table 不允许循环、number provider 各类型语义
- 不采用：文档正文与图片
- 落地：`LootTableShape`
- 出处：https://zh.minecraft.wiki/w/战利品表

## 18. Mojang Brigadier
- 许可证：MIT（COMPATIBLE）
- 采用：命令节点字面量/参数分支、任意文本位置的补全计算、递归节点重定向
- 不采用：游戏内指令注册实现
- 落地：`CommandShape`
- 出处：https://github.com/Mojang/brigadier

## 19. ReplayMod/preprocessor + ReplayMod/remap
- 许可证：GPL-3.0-or-later（STRONG_COPYLEFT）
- 采用：构建期源码预处理：//#if MC >= N、//$$ 非生效分支、@Pattern 类型感知替换、 per-version 覆写文件、映射源自动对齐
- 不采用：不纳入交付 jar、不复制其源码；仅作外部构建工具
- 落地：`(build-time)`
- 出处：https://github.com/ReplayMod/preprocessor

## 20. FabricMC mapping-io / fabric-loom / Mixin / yarn
- 许可证：Apache-2.0 / MIT / MIT / CC0（COMPATIBLE）
- 采用：映射文件读写、Loom 变体、Mixin 框架、Yarn 自由映射的既有供应链口径
- 不采用：无（沿用现有构建链，不新增依赖）
- 落地：`(build-time)`
- 出处：https://github.com/FabricMC/mapping-io

## 21. Recipe-search (uxine)
- 许可证：MIT（COMPATIBLE）
- 采用：客户端本地 ResourceManager 重建 RecipeManager、七类生产配方、 placementInfo/Ingredient、display 解析、recycles 与 signature 去重、名称三路打分
- 不采用：Z 键、悬停追踪、赭石色高亮、地面掉落物/背包槽位/已开箱缓存
- 落地：`ClientRecipeIndex`
- 出处：https://modrinth.com/mod/recipe-search

## 接线位置
- `RecipeGraph` → SccSolver / CostLedger / RecipeTreePolicy / StockPruner
- `SourceResolver` → SourcePriority
- `StructureProvenanceGuard` → ProvenanceBitmap / ServuxWire
- `AcquisitionPlanner.diagnose` → CommunityReferences / SearchApiShape / LootTableShape / CommandShape / SourcePriority
- `ClientRecipeIndex` → CommunityReferences（诊断计数）
- **世界扫描** → 既有 Baritone 依赖（无本仓新增实现）

## 边界
- 强/弱 copyleft 项目一律只采用机制并独立重写，未复制源码；GPL 预处理工具仅在构建期使用。
- 标注 UNVERIFIED 的条目按最保守口径处理，合并前需核实上游 LICENSE。
- 全部为静态接线与自检通过，未编译模组、未实机验证运行行为。
