package adris.altoclef.commandsystem.args;

import adris.altoclef.commandsystem.StringReader;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.commandsystem.exception.CommandNotFinishedException;
import adris.altoclef.multiversion.serverdata.DynamicCraftHints;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * 运行期标签 ID 参数：候选来自服务端同步后重建的标签索引，不写死任何标签。
 * 输入的 # 前缀可选；补全时统一给出带 # 的规范化 ID。
 */
public class DynamicTagArg extends Arg<String> {

    public DynamicTagArg(String name) {
        super(name);
    }

    public DynamicTagArg(String name, String defaultValue) {
        super(name, defaultValue);
    }

    public DynamicTagArg(String name, String defaultValue, boolean showDefault) {
        super(name, defaultValue, showDefault);
    }

    public static String parse(StringReader parser) throws CommandException {
        String v = parser.next();
        if (v.isEmpty()) {
            throw new CommandNotFinishedException("运行期标签 ID 不能为空");
        }
        return v.startsWith("#") ? v : "#" + v;
    }

    @Override
    public Stream<String> getSuggestions(StringReader reader) {
        String prefix = "";
        try {
            prefix = reader.peek();
        } catch (Exception ignored) {
            // 无剩余 token 时给出全量候选
        }
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String tag : DynamicCraftHints.tagIds()) {
            if (tag.toLowerCase(Locale.ROOT).startsWith(p)
                    || tag.toLowerCase(Locale.ROOT).startsWith("#" + p)) {
                out.add(tag);
            }
        }
        return out.stream();
    }

    @Override
    protected StringParser<String> getParser() {
        return DynamicTagArg::parse;
    }

    @Override
    public String getTypeName() {
        return "RuntimeTag";
    }

    @Override
    public Class<String> getType() {
        return String.class;
    }
}
