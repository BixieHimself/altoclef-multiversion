# 社区成果引用清单

> 本仓作为「整合者」：核心不写死内容，算法与机制采用社区已验证的实现思路。
> 本表只登记**真实落地**的引用（有代码消费点或既有依赖复用），不登记纯展示/装饰条目；
> 每条 adopted 描述限于本仓实际实现的部分，未落地的上游特性写在"不采用"里。
> 由 `CommunityReferences.java` 生成，`verify-community.sh` 逐条校验、拦截死成员并实跑纯 JDK 层。

许可证分组：`COMPATIBLE`（MIT/Apache-2.0/CC0）｜`WEAK_COPYLEFT`（LGPL，只采机制、独立重写）｜
`STRONG_COPYLEFT`（GPL，仅构建期工具、不进交付 jar）｜`UNVERIFIED`（未逐字核实，按最保守口径）。

共 **12** 条引用。

> 世界扫描/缓存由**既有 Baritone 依赖**直接提供（`IWorldScanner` / `CachedWorld` /
> `MineProcess`），本仓不写第二套扫描器，只消费统一结果事件。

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
- 采用：multiplier=ceil(req/out)=(B+A-1)/B、合并与缩放、1000 步硬上限、 Σceil(n/64) 槽位估算
- 不采用：GUI、数学计算器、配方库分组与导入导出
- 落地：`CostLedger`
- 出处：https://wiki.3facfe.com/justenoughcalculation

## 4. EMI (Emi)
- 许可证：MIT（COMPATIBLE）
- 采用：只跟随七类生产配方且优先 crafting table；配方 ID 含选矿/加工/解包形状时不跟随 渲染、书签、配方填充按钮、屏幕与按键；
- 不采用：未落地：跟随产物所属 mod 的配方、标签全体成员判定、催化剂只计一次
- 落地：`RecipeTreePolicy`
- 出处：https://modrinth.com/mod/emi

## 5. minecraft-recipe-graph (Jacob-Lasky)
- 许可证：开源仓库（许可证未逐字核实）（UNVERIFIED）
- 采用：按真实已知集剪枝、矿石终止（矿是去挖不是去合成）、稳定排序的购物清单
- 不采用：AE2 存档解析 Python 实现、HTML 视图；未落地：DIM/region/*.mca 维度可达性证据
- 落地：`StockPruner`
- 出处：https://github.com/Jacob-Lasky/minecraft-recipe-graph

## 6. Belfegor (whitepaper / ARCHITECTURE / COMMANDS)
- 许可证：文档公开（UNVERIFIED）
- 采用：优先已知存储、破坏性来源重罚的阶段次序，以惩罚形式叠加到来源打分
- 不采用：UI、AI advisor、战斗/建造链、持久化 memory 文件
- 落地：`SourcePriority`
- 出处：Belfegor whitepaper / ARCHITECTURE.md / COMMANDS.md

## 7. Baritone (cabaletta) FasterWorldScanner / CachedWorld / MineProcess
- 许可证：LGPL-3.0 (以仓库 LICENSE 为准)（WEAK_COPYLEFT）
- 采用：既有依赖直接提供 IWorldScanner / CachedWorld / MineProcess； 本仓不写第二套扫描器，只消费统一结果事件
- 不采用：A* 寻路执行、破坏/放置方块、渲染；本仓不再写第二套扫描规划类；不复制源码
- 落地：`(既有 Baritone 依赖)`
- 出处：https://deepwiki.com/cabaletta/baritone/7.3-block-filtering-and-searching

## 8. Where Is It (JackFred2)
- 许可证：LGPL-3.0-only（WEAK_COPYLEFT）
- 采用：SearchInvoker.EVENT 多发起者、canSend 能力位、id=-1 通用通道、10 秒配对清理
- 不采用：按键 Y、赭石色渲染、YACL 配置屏、任何源码复制
- 落地：`SearchInvoker (acquire)`
- 出处：https://github.com/JackFred2/WhereIsIt

## 9. Fabric API fabric-recipe-api-v1 / RecipeSynchronization
- 许可证：Apache-2.0（COMPATIBLE）
- 采用：1.21.2+ 原版不再全量下发配方，fabric:recipe_sync 才是可信配方 ID 来源； 既有接收器按 serializer 分组解码成 RecipeEntry
- 不采用：自定义配方类型与工作站点的实现内容
- 落地：`FabricNetworkingBridge (jeibridge)`
- 出处：https://docs.fabricmc.net/zh_cn/develop/custom-recipe-types

## 10. ReplayMod/preprocessor + ReplayMod/remap
- 许可证：GPL-3.0-or-later（STRONG_COPYLEFT）
- 采用：构建期源码预处理：//#if MC >= N、//$$ 非生效分支、@Pattern 类型感知替换、 per-version 覆写文件、映射源自动对齐
- 不采用：不纳入交付 jar、不复制其源码；仅作外部构建工具
- 落地：`(build-time)`
- 出处：https://github.com/ReplayMod/preprocessor

## 11. FabricMC mapping-io / fabric-loom / Mixin / yarn
- 许可证：Apache-2.0 / MIT / MIT / CC0（COMPATIBLE）
- 采用：映射文件读写、Loom 变体、Mixin 框架、Yarn 自由映射的既有供应链口径
- 不采用：无（沿用现有构建链，不新增依赖）
- 落地：`(build-time)`
- 出处：https://github.com/FabricMC/mapping-io

## 12. Recipe-search (uxine)
- 许可证：MIT（COMPATIBLE）
- 采用：客户端本地 ResourceManager 重建 RecipeManager、七类生产配方、 placementInfo/Ingredient、display 解析、recycles 与 signature 去重、名称三路打分
- 不采用：Z 键、悬停追踪、赭石色高亮、地面掉落物/背包槽位/已开箱缓存
- 落地：`ClientRecipeIndex`
- 出处：https://modrinth.com/mod/recipe-search

## 接线位置
- `RecipeGraph` → SccSolver / CostLedger / RecipeTreePolicy
- `SourceResolver` → SourcePriority（唯一排序入口 `sortSources`）
- `AcquisitionPlanner` → StockPruner（have 来自 `resolver.knownIds()`）、CommunityReferences
- **世界扫描** → 既有 Baritone 依赖（无本仓新增实现）

## 边界
- 强/弱 copyleft 项目只采用机制并独立重写，未复制源码；GPL 预处理工具仅在构建期使用。
- 标注 UNVERIFIED 的条目按最保守口径处理，合并前需核实上游 LICENSE。
- 自检覆盖静态接线、零死成员、纯 JDK 层编译与实跑；模组整体未编译、未实机验证运行行为。
