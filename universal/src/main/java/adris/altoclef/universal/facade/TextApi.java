package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.TextLine;

import java.util.List;

/**
 * 文本与玩家提示门面：替代 TextVer / MinecraftClientVer / InGameHudVer 的直接调用。
 *
 * 核心要什么：给玩家发聊天消息与动作栏提示（ChatReadMixin 的入口、Task 的 onComplete 提示）、
 * 设置标题（Title）、把聊天/日志转成可比较的纯串（文字匹配任务、Debug.log），
 * 以及 GameOverlayMixin 要画的那层 HUD 文本（由分片注入 InGameHud/Hud，核心只喂内容）。
 * 26.x 的 Text 已是 component 体系且 Hud 的 draw 签名大改，差异全在分片。
 *
 * 约定：所有 styled 串使用「§」旧式颜色码（分片负责与 26.x 的 Style 互转），
 * plain 为去除全部格式码后的可匹配文本；核心做关键字匹配只用 plain。
 */
public interface TextApi {

    /** 核心要：往玩家聊天栏发一条消息（等价 player.sendMessage）。 */
    void sendChat(TextLine line);

    /** 核心要：动作栏提示（BARitone 状态、任务切换），覆盖式单行。 */
    void setActionBar(TextLine line);

    /** 核心要：居中标题 + 副标题，ticks 为 0 表示只显示一帧。 */
    void showTitle(TextLine title, TextLine subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks);

    /** 核心要：把服务端发来的聊天组件（可能是 JSON）解析成可匹配的纯串，失败返回 raw 的纯串版。 */
    TextLine parse(String rawOrJson);

    /** 核心要：多段文本拼接（TextVer 的 copy/append 语义），返回新对象不改入参。 */
    TextLine join(List<TextLine> parts, String separator);

    /** 核心要：设置 GameOverlayMixin 渲染的 AltoClef HUD 行；空表即隐藏。只在 tick 线程调用。 */
    void setHudLines(List<TextLine> lines);

    /** 核心要：HUD 是否启用（Settings 里开关），分片据此决定 draw 注入是否早退。 */
    boolean isHudEnabled();

    /** 核心要：把异常/调试信息打到游戏日志与聊天（Debug.logError 的落地）。 */
    void logError(String tag, Throwable error);
}
