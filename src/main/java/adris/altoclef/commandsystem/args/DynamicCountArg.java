package adris.altoclef.commandsystem.args;

import adris.altoclef.commandsystem.StringReader;
import adris.altoclef.commandsystem.exception.BadCommandSyntaxException;
import adris.altoclef.commandsystem.exception.CommandNotFinishedException;

import java.util.List;
import java.util.stream.Stream;

/**
 * 「ID 后面一个空格一个数字」的可选数量参数：不写默认 1。
 *
 * 与 ItemTargetArg / 静态资源表无关，专供动态目录版的 @get / @acquire：
 *   @get minecraft:white_wool        -> 1 个
 *   @get minecraft:white_wool 16     -> 16 个
 * 上限 100000，防止误输把配方树放大到无意义规模；非正整数报语法错误而不是静默取 1。
 */
public class DynamicCountArg extends Arg<Integer> {

    public static final int MAX_COUNT = 100_000;

    public DynamicCountArg(String name, int defaultValue) {
        super(name, defaultValue);
    }

    public DynamicCountArg(String name, int defaultValue, boolean showDefault) {
        super(name, defaultValue, showDefault);
    }

    public static Integer parse(StringReader parser) throws BadCommandSyntaxException,
            CommandNotFinishedException {
        String v = parser.next();
        if (v.isEmpty()) {
            throw new CommandNotFinishedException("数量不能为空");
        }
        int n;
        try {
            n = Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new BadCommandSyntaxException("数量必须是整数，收到 '" + v + "'");
        }
        if (n <= 0) {
            throw new BadCommandSyntaxException("数量必须为正整数，收到 " + n);
        }
        if (n > MAX_COUNT) {
            throw new BadCommandSyntaxException("数量上限 " + MAX_COUNT + "，收到 " + n);
        }
        return n;
    }

    @Override
    public Stream<String> getSuggestions(StringReader reader) {
        return List.of("1", "4", "8", "16", "32", "64").stream();
    }

    @Override
    protected StringParser<Integer> getParser() {
        return DynamicCountArg::parse;
    }

    @Override
    public String getTypeName() {
        return "PositiveInteger";
    }

    @Override
    public Class<Integer> getType() {
        return Integer.class;
    }
}
