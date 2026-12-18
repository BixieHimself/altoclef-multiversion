package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区成果引用登记表：本仓 "整合者" 角色的单一事实来源。
 *
 * 每条记录写清：上游项目、许可证、本次采用的具体机制、明确不采用的部分、落地类、出处。
 * 许可证分组决定引用方式：
 *   COMPATIBLE  —— MIT / Apache-2.0 / CC0，可放心采用机制与接口形状；
 *   WEAK_COPYLEFT —— LGPL-3.0-only 等，只采用机制并独立重写，不复制源码、不做动态链接替代；
 *   STRONG_COPYLEFT —— GPL-3.0，仅作构建期工具/外部服务使用，不纳入交付 jar、不复制源码；
 *   UNVERIFIED —— 许可证未核实，按最保守口径处理（独立重写 + 标注）。
 *
 * 每次 diagnose() 与 verify-community.sh 都读这张表，避免出现"引用了但说不清出处/许可证"，
 * 也避免把 GPL/LGPL 源码混进 MIT 单片 jar。
 */
public final class CommunityReferences {

    public enum LicenseClass {
        COMPATIBLE, WEAK_COPYLEFT, STRONG_COPYLEFT, UNVERIFIED
    }

    public static final class Ref {
        public final String project;
        public final String license;
        public final LicenseClass licenseClass;
        public final String adopted;
        public final String rejected;
        public final String landingClass;
        public final String source;

        Ref(String project, String license, LicenseClass cls, String adopted,
            String rejected, String landingClass, String source) {
            this.project = project;
            this.license = license;
            this.licenseClass = cls;
            this.adopted = adopted;
            this.rejected = rejected;
            this.landingClass = landingClass;
            this.source = source;
        }
    }

    private static final List<Ref> REFS = new ArrayList<>();

    private static void add(String p, String lic, LicenseClass cls, String adopted,
                            String rejected, String landing, String src) {
        REFS.add(new Ref(p, lic, cls, adopted, rejected, landing, src));
    }

    static {
        // ---- 配方图 / 合成树 / 代价计算 ----
        add("AE2CraftingPlanImprove (Circulate233, 上游 AE2-Supergiant)", "LGPL-3.0 (AE2 系)",
                LicenseClass.WEAK_COPYLEFT,
                "图建模 + Tarjan SCC 求解递归配方 + 分支 memo；43s→80ms→<20ms 的重复模拟消除",
                "AE2 CPU / Pattern Provider / ME 网络实体模型；不复制源码",
                "SccSolver", "https://github.com/Circulate233/AE2CraftingPlanImprove");
        add("Applied Energistics 2 (autocrafting)", "LGPL-3.0",
                LicenseClass.WEAK_COPYLEFT,
                "递归配方不可由朴素展开处理、需显式 SCC 判定的问题定义",
                "ME 系统、样板、CPU 等全部游戏内容；不复制源码",
                "SccSolver", "https://guide.appliedenergistics.org/26.1/ae2-mechanics/autocrafting");
        add("Just Enough Calculation (towdium)", "MIT (JEC 系)",
                LicenseClass.COMPATIBLE,
                "multiplier=ceil(req/out)=(B+A-1)/B、合并与缩放、1000 步硬上限、"
                        + "STEPS 贪心重排与死胡同逆序回退、Σceil(n/64) 槽位估算",
                "GUI、数学计算器、配方库分组与导入导出",
                "CostLedger", "https://wiki.3facfe.com/justenoughcalculation");
        add("EMI (Emi)", "MIT",
                LicenseClass.COMPATIBLE,
                "配方树展开到基础资源：跟随产物所属 mod 的配方、优先 crafting table、"
                        + "不跟随循环/选矿/存储块解包、标签仅当全体成员都需合成才解析、催化剂只计一次",
                "渲染、书签、配方填充按钮、屏幕与按键",
                "RecipeTreePolicy", "https://modrinth.com/mod/emi");
        add("minecraft-recipe-graph (Jacob-Lasky)", "开源仓库（许可证未逐字核实）",
                LicenseClass.UNVERIFIED,
                "按已有库存剪枝、矿石终止（矿是去挖不是去合成）、维度 .mca 作为可到达性证据、"
                        + "分层 build/plan/have 三阶段",
                "AE2 存档解析 Python 实现、HTML 视图",
                "StockPruner", "https://github.com/Jacob-Lasky/minecraft-recipe-graph");
        add("Belfegor (whitepaper / ARCHITECTURE / COMMANDS)", "文档公开",
                LicenseClass.UNVERIFIED,
                "@get 依赖树、来源优先级（已有库存→光标→掉落→潜影盒→容器→采集→合成）、"
                        + "输出数量复核、@craftaudit 机械式实证、任务树可恢复",
                "UI、AI advisor、战斗/建造链、持久化 memory 文件",
                "SourcePriority", "Belfegor whitepaper / ARCHITECTURE.md / COMMANDS.md");
        add("EternalExchange (aliyounes)", "非自由许可证（站点声明）",
                LicenseClass.UNVERIFIED,
                "世界加载时遍历全配方图为所有物品定价的思路",
                "等价交换玩法与全部游戏内容",
                "RecipeTreePolicy", "https://aliyounes.dev/work/eternal-exchange");

        // ---- 世界扫描 / 缓存：Baritone 已是本仓既有依赖，只登记复用事实，不写第二套实现 ----
        add("Baritone (cabaletta) FasterWorldScanner / CachedWorld / MineProcess",
                "LGPL-3.0 (以仓库 LICENSE 为准)", LicenseClass.WEAK_COPYLEFT,
                "既有依赖直接提供 IWorldScanner.scanChunkRadius / repack / CachedWorld / MineProcess"
                        + "（调色板 boolean[] O(1)、2-bit 分类、x>>9 换算、prune、过期、"
                        + "blacklist/GoalComposite）；本仓不再写扫描规划类，只消费统一结果事件",
                "A* 寻路执行、破坏/放置方块、渲染；本仓不再写第二套扫描规划类；不复制源码",
                "(既有 Baritone 依赖)", "https://deepwiki.com/cabaletta/baritone/7.3-block-filtering-and-searching");
        add("Baritone Pathing features", "LGPL-3.0 (以仓库 LICENSE 为准)",
                LicenseClass.WEAK_COPYLEFT,
                "既有 Baritone 依赖提供的增量代价回退选段、0.01 tick 最小改进重传播阈值、"
                        + "回溯代价偏好、blockBreakAdditionalPenalty 与 blocksToAvoidBreaking 口径",
                "路径执行器本体；本层只引用其结论做来源打分，不实现寻路；不复制源码",
                "(既有 Baritone 依赖)", "Baritone Pathing features 文档");
        add("Wurst Search (ChunkSearcherCoordinator)", "GPL-3.0 (Wurst 系)",
                LicenseClass.STRONG_COPYLEFT,
                "仅作机制对照：每区块搜索器 + 线程池增量替换、只读客户端已加载区块不额外发包；"
                        + "该能力已由既有 Baritone 依赖覆盖，本仓不落地实现",
                "渲染高亮、客户端模块体系；不落地实现；任何源码复制",
                "(不落地：Baritone 已覆盖)", "https://github.com/Wurst-Imperium/Wurst7 (Search / ChunkSearcherCoordinator)");
        add("Protected Structures / Structure Protection (SighFye)", "未逐字核实",
                LicenseClass.UNVERIFIED,
                "StructureStart.placeInChunk 时给每个实际生成方块打结构 ID、逐区块 compact bitmap 直接查表、"
                        + "无 tick handler 无世界扫描、安装前已生成结构不可追溯",
                "保护/拦截玩家破坏的玩法逻辑、Mod Menu 配置屏",
                "ProvenanceBitmap", "https://mineuniverse.net/mod/protected-structures");
        add("Structural Safety (CurseForge)", "未逐字核实",
                LicenseClass.UNVERIFIED,
                "按结构 ID 通配符配置、审计日志行格式、服务端-only 模式用原版包交互",
                "冒险模式临时提权、传送逃生指令",
                "ProvenanceBitmap", "https://www.curseforge.com/minecraft/mc-mods/structural-safety");

        // ---- 服务端下发 / 协议 / 双端 ----
        add("Servux (sakura-ryoko) + MiniHUD HudDataManager", "LGPL-3.0 (masa 系)",
                LicenseClass.WEAK_COPYLEFT,
                "协议版本握手与 METADATA_REQUEST、五通道与版本号、PacketSplitter 分片上限"
                        + "（S2C 1,048,571/64MB、C2S 32,762/16MB）、ReadingSession 会话、"
                        + "MAX_FAILURES=4 注销、结构框 30 秒过期、缓存 50ms 刷新/2.5s 超时/每 tick 5 次限速",
                "Litematica 粘贴、投影文件、权限节点、任何源码复制",
                "ServuxWire", "https://deepwiki.com/sakura-ryoko/servux/5-network-communication");
        add("Where Is It (JackFred2)", "LGPL-3.0-only",
                LicenseClass.WEAK_COPYLEFT,
                "SearchInvoker.EVENT 多发起者、canSend 能力位、id=-1 通用通道、10 秒配对清理、"
                        + "NestedItemStackSearcher / BlockSearcher / ConnectedBlocksGrabber / Criterion.Type、"
                        + "纯服务端时裸客户端用 /whereis",
                "按键 Y、赭石色渲染、YACL 配置屏、任何源码复制",
                "SearchApiShape", "https://github.com/JackFred2/WhereIsIt");
        add("Fabric API fabric-recipe-api-v1 / RecipeSynchronization", "Apache-2.0",
                LicenseClass.COMPATIBLE,
                "1.21.2+ 原版不再全量下发配方，opt-in 同步 API 才是可信配方 ID 来源；"
                        + "RecipeSynchronization.synchronizeRecipeSerializer / getSynchronizedRecipes",
                "自定义配方类型与工作站点的实现内容",
                "ServuxWire", "https://docs.fabricmc.net/zh_cn/develop/custom-recipe-types");
        add("ViaVersion Recipe Fix (yuna0x0)", "MIT",
                LicenseClass.COMPATIBLE,
                "fabric:recipe_sync 在 1.21.10+ 的跨协议兼容边界：非原生协议客户端必须跳过该包",
                "ViaVersion API 集成与服务端拦截逻辑源码",
                "ServuxWire", "https://modrinth.com/mod/viaversion-recipe-fix");

        // ---- 数据格式 / 工具链 ----
        add("Minecraft Wiki 战利品表格式", "CC BY-NC-SA 3.0 (文档)",
                LicenseClass.UNVERIFIED,
                "alternatives 取首个成功 / group 全取 / sequence 遇失败即止、tag expand、"
                        + "loot_table 不允许循环、number provider 各类型语义",
                "文档正文与图片",
                "LootTableShape", "https://zh.minecraft.wiki/w/战利品表");
        add("Mojang Brigadier", "MIT",
                LicenseClass.COMPATIBLE,
                "命令节点字面量/参数分支、任意文本位置的补全计算、递归节点重定向",
                "游戏内指令注册实现",
                "CommandShape", "https://github.com/Mojang/brigadier");
        add("ReplayMod/preprocessor + ReplayMod/remap", "GPL-3.0-or-later",
                LicenseClass.STRONG_COPYLEFT,
                "构建期源码预处理：//#if MC >= N、//$$ 非生效分支、@Pattern 类型感知替换、"
                        + "per-version 覆写文件、映射源自动对齐",
                "不纳入交付 jar、不复制其源码；仅作外部构建工具",
                "(build-time)", "https://github.com/ReplayMod/preprocessor");
        add("FabricMC mapping-io / fabric-loom / Mixin / yarn", "Apache-2.0 / MIT / MIT / CC0",
                LicenseClass.COMPATIBLE,
                "映射文件读写、Loom 变体、Mixin 框架、Yarn 自由映射的既有供应链口径",
                "无（沿用现有构建链，不新增依赖）",
                "(build-time)", "https://github.com/FabricMC/mapping-io");
        add("Recipe-search (uxine)", "MIT",
                LicenseClass.COMPATIBLE,
                "客户端本地 ResourceManager 重建 RecipeManager、七类生产配方、"
                        + "placementInfo/Ingredient、display 解析、recycles 与 signature 去重、名称三路打分",
                "Z 键、悬停追踪、赭石色高亮、地面掉落物/背包槽位/已开箱缓存",
                "ClientRecipeIndex", "https://modrinth.com/mod/recipe-search");
    }

    private CommunityReferences() {
    }

    public static List<Ref> all() {
        return Collections.unmodifiableList(REFS);
    }

    public static int count() {
        return REFS.size();
    }

    public static List<Ref> byClass(LicenseClass cls) {
        List<Ref> out = new ArrayList<>();
        for (Ref r : REFS) if (r.licenseClass == cls) out.add(r);
        return out;
    }

    /** 供 @shelldiag / 自检消费的结构化诊断。 */
    public static Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("references", REFS.size());
        m.put("compatible", byClass(LicenseClass.COMPATIBLE).size());
        m.put("weakCopyleft", byClass(LicenseClass.WEAK_COPYLEFT).size());
        m.put("strongCopyleft", byClass(LicenseClass.STRONG_COPYLEFT).size());
        m.put("unverified", byClass(LicenseClass.UNVERIFIED).size());
        List<String> projects = new ArrayList<>();
        for (Ref r : REFS) projects.add(r.project);
        m.put("projects", projects);
        return m;
    }

    /** 强/弱 copyleft 项必须声明独立重写：自检据此拦截许可证污染。 */
    public static boolean declaresIndependentRewrite(Ref r) {
        return r.rejected.contains("不复制") || r.rejected.contains("任何源码复制")
                || r.adopted.contains("独立") || r.rejected.contains("仅作外部构建工具")
                || r.rejected.contains("不纳入交付 jar");
    }
}
