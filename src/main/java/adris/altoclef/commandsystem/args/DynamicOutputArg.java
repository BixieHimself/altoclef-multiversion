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
 * 运行期配方产物参数：候选来自运行期配方快照的 outputId 索引，不写死任何产物。
 * 用于按配方反查原料的命令（@catalog ingredients / 后续任务层按运行期配方组装）。
 */
public class DynamicOutputArg extends Arg<String> {

    public DynamicOutputArg(String name) {
        super(name);
    }

    public DynamicOutputArg(String name, String defaultValue) {
        super(name, defaultValue);
    }

    public DynamicOutputArg(String name, String defaultValue, boolean showDefault) {
        super(name, defaultValue, showDefault);
    }

    public static String parse(StringReader parser) throws CommandException {
        String v = parser.next();
        if (v.isEmpty()) {
            throw new CommandNotFinishedException("运行期产物 ID 不能为空");
        }
        return v;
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
        for (String id : DynamicCraftHints.knownOutputs()) {
            if (id.toLowerCase(Locale.ROOT).startsWith(p)) out.add(id);
        }
        return out.stream();
    }

    @Override
    protected StringParser<String> getParser() {
        return DynamicOutputArg::parse;
    }

    @Override
    public String getTypeName() {
        return "RuntimeRecipeOutput";
    }

    @Override
    public Class<String> getType() {
        return String.class;
    }
}
