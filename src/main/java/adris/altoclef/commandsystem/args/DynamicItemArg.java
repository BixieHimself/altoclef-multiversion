package adris.altoclef.commandsystem.args;

import adris.altoclef.commandsystem.StringReader;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.commandsystem.exception.CommandNotFinishedException;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;

import java.util.List;
import java.util.stream.Stream;

/**
 * 运行期物品 ID 参数：候选来自运行期注册表，不是源码内置物品表。
 *
 * 与 CataloguedItemArg 的区别：后者以 TaskCatalogue 的静态资源表为准（写死名称），
 * 本类以 DynamicItemResolver.suggestions() 为准（运行期目录），因此 1.21～26.3 与其他 mod
 * 注册的物品都能被 tab 补全识别。
 *
 * 解析策略刻意宽松：只要求非空 token，合法性交给 DynamicItemResolver.resolve() 判定并给出
 * AMBIGUOUS / NOT_SYNCED / UNKNOWN 等明确状态。这样目录尚未同步时不会把用户输入误判成语法错误。
 */
public class DynamicItemArg extends Arg<String> {

    public DynamicItemArg(String name) {
        super(name);
    }

    public DynamicItemArg(String name, String defaultValue) {
        super(name, defaultValue);
    }

    public DynamicItemArg(String name, String defaultValue, boolean showDefault) {
        super(name, defaultValue, showDefault);
    }

    public static String parse(StringReader parser) throws CommandException {
        String value = parser.next();
        if (value.isEmpty()) {
            throw new CommandNotFinishedException("运行期物品 ID 不能为空");
        }
        return value;
    }

    @Override
    public Stream<String> getSuggestions(StringReader reader) {
        String prefix = "";
        try {
            prefix = reader.peek();
        } catch (Exception ignored) {
            // 无剩余 token 时给出全量候选
        }
        List<String> list = DynamicItemResolver.suggestions(prefix);
        return list.stream();
    }

    @Override
    protected StringParser<String> getParser() {
        return DynamicItemArg::parse;
    }

    @Override
    public String getTypeName() {
        return "RuntimeItem";
    }

    @Override
    public Class<String> getType() {
        return String.class;
    }
}
