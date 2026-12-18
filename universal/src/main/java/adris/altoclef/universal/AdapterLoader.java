package adris.altoclef.universal;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/**
 * 分片装载器：只把「匹配当前节点的那一份」解压、校验、用子 ClassLoader 隔离加载。
 *
 * 隔离策略：
 *  - 子 ClassLoader 的 parent 是壳的 ClassLoader（能看到 JDK + 壳的门面接口/自建 DTO），
 *    但 {@link #loadClass} 对 adapter 私有包（adris.altoclef.<node>.** 与 baritone.**）优先子加载，
 *    防止不同节点的同名类串味；门面包 adris.altoclef.universal.facade.** 与 compat.** 强制走 parent，
 *    保证壳与分片持有同一个接口 Class 对象（否则 ClassCastException）。
 *  - 进程内全局只允许一个 AdapterHandle；第二次 load 直接抛错（明确拒绝同时加载两族 / 两节点）。
 *
 * 待 Runner 实测：
 *  - 分片内 Baritone 是否自带 fabric.mod.json（若自带，子 ClassLoader 只取 class，不把其
 *    fabric.mod.json 当 mod 注册，避免 Loader 重复识别；当前实现只读 class/资源，不交给 Loader）；
 *  - 26.x 分片为 Java 25（major 69），在 Java 21 JVM 上必然 UnsupportedClassVersionError，
 *    此处转成「请用 Java 25 启动 26.x」的人话错误；26.x 实际由 Java 25 JVM 启动壳（壳 major 65 可向下兼容）。
 */
public final class AdapterLoader {

    /** 门面与 Mixin 桥接包必须由壳（parent）提供，分片不得自带副本。 */
    private static final String[] PARENT_FIRST_PREFIXES = {
            "adris.altoclef.universal.",
            "java.",
            "javax.",
            "jdk.",
            "sun."
    };

    private static final AtomicBoolean LOADED = new AtomicBoolean(false);
    private static volatile AdapterHandle CURRENT;

    private AdapterLoader() {
    }

    public static final class AdapterHandle {
        public final RuntimeVersion runtime;
        public final AdapterManifest.Entry entry;
        public final Path extractDir;
        public final AdapterClassLoader classLoader;
        public final Object adapterInstance;

        AdapterHandle(RuntimeVersion runtime, AdapterManifest.Entry entry, Path extractDir,
                      AdapterClassLoader classLoader, Object adapterInstance) {
            this.runtime = runtime;
            this.entry = entry;
            this.extractDir = extractDir;
            this.classLoader = classLoader;
            this.adapterInstance = adapterInstance;
        }

        /**
         * 由入口反射调用分片适配器的 onInitialize。按以下优先级匹配，兼容「分片不依赖壳」的形态：
         *  1) public static void onInitialize()          —— 推荐；分片零 universal.* 编译期依赖；
         *  2) public void onInitialize(Object)            —— 实例方法，直接传 RuntimeVersion 实例；
         *  3) public void onInitialize(RuntimeVersion)    —— 旧契约（分片 compileOnly 壳门面时）；
         * 每级同时接受 static 与实例方法（static 调用时 target 传 null）。
         * 分片自己抛出的原始异常经 InvocationTargetException 抛出，供 UniversalEntrypoint 包装。
         */
        public void initialize() throws ReflectiveOperationException {
            Method m = resolveInitializer(adapterInstance.getClass());
            Object target = Modifier.isStatic(m.getModifiers()) ? null : adapterInstance;
            Object[] args = m.getParameterCount() == 0 ? new Object[0] : new Object[]{runtime};
            m.invoke(target, args);
        }

        /** 三级匹配；任一级命中即返回，全不命中抛带契约说明的 NoSuchMethodException。 */
        private Method resolveInitializer(Class<?> adapterClass) throws NoSuchMethodException {
            Method zero = findInitializer(adapterClass, 0);
            if (zero != null) {
                return zero;
            }
            Method objectArg = findInitializer(adapterClass, Object.class);
            if (objectArg != null) {
                return objectArg;
            }
            Method typed = findInitializer(adapterClass, RuntimeVersion.class);
            if (typed != null) {
                return typed;
            }
            throw new NoSuchMethodException(describeMissingInitializer(adapterClass));
        }

        /** 只认 public、返回 void、参数个数匹配的 onInitialize；getMethods 覆盖继承方法。 */
        private static Method findInitializer(Class<?> c, int argCount) {
            for (Method m : c.getMethods()) {
                if (m.getName().equals("onInitialize") && m.getParameterCount() == argCount
                        && m.getReturnType() == void.class && Modifier.isPublic(m.getModifiers())) {
                    return m;
                }
            }
            return null;
        }

        private static Method findInitializer(Class<?> c, Class<?> argType) {
            for (Method m : c.getMethods()) {
                if (m.getName().equals("onInitialize") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0] == argType && m.getReturnType() == void.class
                        && Modifier.isPublic(m.getModifiers())) {
                    return m;
                }
            }
            return null;
        }

        private String describeMissingInitializer(Class<?> c) {
            return "分片 " + entry.file + "（节点 " + runtime.node().id() + "）的入口类 " + c.getName()
                    + " 没有可调用的 onInitialize。契约（任选其一）："
                    + "public static void onInitialize() / public void onInitialize(Object) / "
                    + "public void onInitialize(RuntimeVersion)；且需 public 无参构造。"
                    + "现有 public 方法：" + java.util.Arrays.toString(c.getMethods());
        }
    }

    /**
     * 装载匹配节点的分片。任何一步失败都抛带上下文的 IllegalStateException，绝不静默降级。
     *
     * @param gameDir  Minecraft 实例目录（FabricLoader.getInstance().getGameDir() 的绝对路径）
     * @param rv       已探测的运行期版本
     * @param manifest 已解析并 requireCompatible 过的清单
     */
    public static AdapterHandle load(Path gameDir, RuntimeVersion rv, AdapterManifest manifest) {
        if (!LOADED.compareAndSet(false, true)) {
            AdapterHandle cur = CURRENT;
            throw new IllegalStateException("AltoClef 通用壳拒绝加载第二个分片：当前已加载 "
                    + (cur == null ? "<未知>" : cur.runtime.node().id() + "(" + cur.runtime.group().id() + ")")
                    + "，本次请求 " + rv.node().id() + "(" + rv.group().id()
                    + ")。legacy 与 modern 分片不得同时存在，也不得在同一 JVM 内切换。");
        }
        try {
            AdapterManifest.Entry entry = manifest.requireCompatible(rv);
            Path extractDir = gameDir.resolve(".altoclef").resolve("adapters").resolve(rv.node().extractDirName())
                    .normalize();
            Path jar = extractAndVerify(rv, entry, extractDir);

            // 分片可能由 loom include / embed-baritone 带上 META-INF/jars/ 下的嵌套 jar；
            // 自定义 ClassLoader 不走 Fabric Loader 的 nested-jar 发现，必须显式解压并纳入 URL，
            // 否则分片第一次引用嵌套 jar 里的类就 NoClassDefFoundError。
            List<URL> urls = new ArrayList<>();
            urls.add(urlOf(jar));
            urls.addAll(extractNestedJars(jar, extractDir));
            AdapterClassLoader cl = new AdapterClassLoader(
                    urls.toArray(new URL[0]), AdapterLoader.class.getClassLoader(), rv, jar);
            Object instance = instantiate(cl, rv, entry);

            AdapterHandle h = new AdapterHandle(rv, entry, extractDir, cl, instance);
            CURRENT = h;
            return h;
        } catch (RuntimeException e) {
            LOADED.set(false);
            throw e;
        } catch (Throwable t) {
            LOADED.set(false);
            throw new IllegalStateException("装载 AltoClef 分片 " + rv.node().id() + " 失败", t);
        }
    }

    public static AdapterHandle current() {
        return CURRENT;
    }

    /** 从壳 jar 内 adapters/ 解压到 .altoclef/adapters/<node>/，并校验 sha256。 */
    private static Path extractAndVerify(RuntimeVersion rv, AdapterManifest.Entry entry, Path extractDir) {
        ClassLoader shell = AdapterLoader.class.getClassLoader();
        String resource = rv.node().adapterEntry();
        byte[] bytes;
        try (InputStream in = shell.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("壳 jar 内找不到分片 " + resource
                        + "（节点 " + rv.node().id() + "）。若 manifest 标记该节点为 self_build，"
                        + "请先在 Runner 产出 :fabric:remapJar 后执行 :collectAdapters 并回填 sha256 再重新打包壳。");
            }
            bytes = in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("读取内嵌分片 " + resource + " 失败", e);
        }
        if (bytes.length == 0) {
            throw new IllegalStateException("内嵌分片 " + resource + " 为空文件，拒绝装载。");
        }
        // 基本完整性：必须是 zip/jar（java.util.zip.ZipFile 没有 Path 构造器，转 File）
        try (ZipFile ignored = new ZipFile(writeTemp(bytes, rv).toFile())) {
            // no-op，仅验证容器可打开
        } catch (ZipException e) {
            throw new IllegalStateException("分片 " + resource + " 不是合法 jar（可能下载到 HTML/截断产物）", e);
        } catch (IOException e) {
            throw new IllegalStateException("分片 " + resource + " 无法打开", e);
        }

        String actual = sha256(bytes);
        if (!entry.hasRealSha()) {
            throw new IllegalStateException("manifest 中节点 " + rv.node().id() + " 的 sha256 仍为『"
                    + AdapterManifest.SHA_PLACEHOLDER + "』（待构建回填），实测 sha256=" + actual
                    + "。生产包必须回填后才可发布；拒绝以未校验分片启动。");
        }
        if (!MessageDigest.isEqual(actual.getBytes(StandardCharsets.UTF_8), entry.sha256.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalStateException("分片 " + resource + " sha256 校验失败：manifest="
                    + entry.sha256 + "，实际=" + actual + "。产物与清单不匹配，拒绝装载。");
        }

        try {
            Files.createDirectories(extractDir);
            Path target = extractDir.resolve(entry.file);
            Path tmp = extractDir.resolve(entry.file + ".part");
            Files.write(tmp, bytes);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            // 清掉历史残留的其他节点 jar，避免「同时存在两族分片」的磁盘状态误导排查。
            Path root = extractDir.getParent();
            if (root != null && Files.isDirectory(root)) {
                try (var s = Files.list(root)) {
                    for (Path p : s.filter(Files::isDirectory)
                            .filter(p -> !p.getFileName().toString().equals(rv.node().extractDirName()))
                            .sorted(Comparator.reverseOrder()).toList()) {
                        // 只删 .altoclef/adapters/<其他节点>/altoclef-adapter-*.jar，不动用户文件。
                        try (var inner = Files.list(p)) {
                            for (Path j : inner.filter(x -> x.getFileName().toString().startsWith("altoclef-adapter-"))
                                    .toList()) {
                                Files.deleteIfExists(j);
                            }
                        }
                    }
                }
            }
            writeMeta(extractDir, rv, entry, actual);
            return target;
        } catch (IOException e) {
            throw new IllegalStateException("解压分片到 " + extractDir + " 失败", e);
        }
    }

    /**
     * 把分片内 META-INF/jars/*.jar 解压到 .altoclef/adapters/<node>/nested/ 并转成 URL。
     *
     * 只认分片自身携带的嵌套 jar（与壳 manifest 的 sha256 校验同一份字节，不额外联网）；
     * 单条损坏只跳过并记警告，不阻断分片装载；目录不存在时返回空列表。
     */
    private static List<URL> extractNestedJars(Path jar, Path extractDir) {
        List<URL> out = new ArrayList<>();
        Path nested = extractDir.resolve("nested");
        try (ZipFile zf = new ZipFile(jar.toFile())) {
            var it = zf.entries();
            while (it.hasMoreElements()) {
                ZipEntry ze = it.nextElement();
                String n = ze.getName();
                if (ze.isDirectory() || !n.startsWith("META-INF/jars/") || !n.endsWith(".jar")) continue;
                String simple = n.substring(n.lastIndexOf('/') + 1);
                if (simple.isEmpty() || simple.contains("..")) continue;
                Path dst = nested.resolve(simple);
                try (InputStream in = zf.getInputStream(ze)) {
                    Files.createDirectories(nested);
                    Files.copy(in, dst, StandardCopyOption.REPLACE_EXISTING);
                }
                if (Files.size(dst) == 0) {
                    System.err.println("[AltoClef][shell] 忽略空的嵌套 jar: " + n);
                    continue;
                }
                // 校验容器可打开，避免把 HTML/截断产物塞进 classpath。
                try (ZipFile ignored = new ZipFile(dst.toFile())) {
                    out.add(urlOf(dst));
                } catch (ZipException e) {
                    System.err.println("[AltoClef][shell] 忽略非法的嵌套 jar: " + n + "（" + e.getMessage() + "）");
                }
            }
        } catch (IOException e) {
            System.err.println("[AltoClef][shell] 读取分片嵌套 jar 失败（不影响分片自身）: " + e);
        }
        if (!out.isEmpty()) {
            System.out.println("[AltoClef][shell] 已纳入 " + out.size() + " 个分片内嵌 jar 到隔离 ClassLoader");
        }
        return out;
    }

    private static Path writeTemp(byte[] bytes, RuntimeVersion rv) throws IOException {
        Path t = Files.createTempFile("altoclef-adapter-" + rv.node().id() + "-", ".jar");
        Files.write(t, bytes);
        t.toFile().deleteOnExit();
        return t;
    }

    /** 十六进制 sha256（小写，无分隔），与 manifest 的 sha256 字段格式一致。 */
    private static String sha256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder(data.length * 2);
            for (byte b : md.digest(data)) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            // JDK 必带 SHA-256，理论不可达；保持 fail-closed
            throw new IllegalStateException("JVM 缺少 SHA-256 MessageDigest", e);
        }
    }

    private static void writeMeta(Path dir, RuntimeVersion rv, AdapterManifest.Entry e, String sha) throws IOException {
        String text = "node=" + rv.node().id() + "\n"
                + "group=" + rv.node().group().id() + "\n"
                + "javaTarget=" + rv.javaTarget() + "\n"
                + "sourceMinecraft=" + rv.rawVersion() + "\n"
                + "reusedNeighbor=" + rv.reusedNeighbor() + "\n"
                + "file=" + e.file + "\n"
                + "sha256=" + sha + "\n"
                + "baritone=" + e.baritoneVersion + "\n"
                + "baritoneSource=" + e.baritoneSource + "\n";
        Files.writeString(dir.resolve("adapter.meta"), text);
    }

    private static URL urlOf(Path p) {
        try {
            return p.toUri().toURL();
        } catch (Exception e) {
            throw new IllegalStateException("分片路径转 URL 失败: " + p, e);
        }
    }

    /** 约定：分片入口类 adris.altoclef.adapter.<NodeClass>.Adapter，实现壳门面 Adapter（反射避免编译期耦合）。 */
    private static Object instantiate(AdapterClassLoader cl, RuntimeVersion rv, AdapterManifest.Entry entry) {
        String name = "adris.altoclef.adapter." + rv.node().name() + ".Adapter";
        Class<?> c;
        try {
            c = Class.forName(name, true, cl);
        } catch (UnsupportedClassVersionError e) {
            int major = -1;
            try (ZipFile zf = new ZipFile(cl.getAdapterJar().toFile())) {
                var en = zf.entries();
                if (en.hasMoreElements()) {
                    // major 从字节码读，失败不影响人话错误
                    major = readMajor(zf, name.replace('.', '/') + ".class");
                }
            } catch (IOException ignored) {
                // 保持 major=-1
            }
            throw new IllegalStateException("分片 " + entry.file + "（节点 " + rv.node().id()
                    + "，族 " + rv.group().id() + "）是用 Java " + rv.javaTarget()
                    + " 编译的（class major 期望 " + rv.javaTargetMajor() + "，实测 "
                    + (major < 0 ? "未知" : major) + "），当前 JVM 是 Java "
                    + Runtime.version().feature() + "，无法加载。请：26.x 用 Java 25 启动；1.21.x 用 Java 21+ 启动，"
                    + "且不要把 26.x 分片装到 Java 21 环境。", e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("分片 " + entry.file + " 中找不到约定入口类 " + name
                    + "。分片需提供 public 无参构造 + public static void onInitialize()（或 "
                    + "onInitialize(Object)/onInitialize(RuntimeVersion)）；分片不需要编译期依赖壳，"
                    + "门面由 parent-first ClassLoader 在运行时提供。确认 remapJar 产物确实打包了 "
                    + name.replace('.', '/') + ".class，且未被 shade/relocate 排除。", e);
        } catch (LinkageError e) {
            throw new IllegalStateException("分片 " + entry.file + " 链接失败（多为与 MC/Baritone 内部类 ABI 不符，"
                    + "常见于『复用邻近产物』场景：" + rv.note() + "）：" + e, e);
        }
        try {
            return c.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("实例化分片入口 " + name + " 失败", e);
        }
    }

    private static int readMajor(ZipFile zf, String entryName) {
        ZipEntry ze = zf.getEntry(entryName);
        if (ze == null) {
            return -1;
        }
        try (InputStream in = zf.getInputStream(ze)) {
            byte[] b = in.readNBytes(8);
            return b.length >= 8 ? ((b[6] & 0xFF) << 8) | (b[7] & 0xFF) : -1;
        } catch (IOException e) {
            return -1;
        }
    }

    /** 子 ClassLoader：门面/壳类父优先，分片私有类与 Baritone 子优先，实现节点间隔离。 */
    public static final class AdapterClassLoader extends URLClassLoader {
        private final RuntimeVersion rv;
        private final Path adapterJar;

        AdapterClassLoader(URL[] urls, ClassLoader parent, RuntimeVersion rv, Path adapterJar) {
            super("altoclef-adapter-" + rv.node().id(), urls, parent);
            this.rv = rv;
            // 不从 URL.getPath() 反解：含空格/中文/URL 编码的路径会失真（%20 等）。
            this.adapterJar = adapterJar;
        }

        public Path getAdapterJar() {
            return adapterJar;
        }

        private static boolean isParentFirst(String name) {
            for (String p : PARENT_FIRST_PREFIXES) {
                if (name.equals(p) || name.startsWith(p)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null) {
                    if (isParentFirst(name)) {
                        loaded = super.loadClass(name, false);
                    } else {
                        try {
                            loaded = findClass(name);
                        } catch (ClassNotFoundException e) {
                            loaded = super.loadClass(name, false);
                        }
                    }
                }
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }
        }

        @Override
        public String toString() {
            return "AdapterClassLoader[" + rv.node().id() + "/" + rv.group().id() + "]";
        }
    }
}
