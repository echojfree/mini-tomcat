package com.minitomcat.loader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * Web 应用类加载器
 * 负责加载 Web 应用的类和资源
 *
 * 知识点：
 * 1. ClassLoader 机制
 * 2. 双亲委派模型
 * 3. 类隔离
 * 4. 热部署支持
 *
 * 面试要点：
 * - 为什么要打破双亲委派模型
 * - 类加载的生命周期
 * - 如何实现类隔离
 * - 热部署的原理
 * - ClassLoader 的三个重要方法：loadClass、findClass、defineClass
 *
 * @author Mini Tomcat
 */
public class WebappClassLoader extends URLClassLoader {

    private static final Logger logger = LoggerFactory.getLogger(WebappClassLoader.class);

    /**
     * Web 应用的根目录
     */
    private final File webappRoot;

    /**
     * WEB-INF/classes 目录
     */
    private final File classesDir;

    /**
     * 是否启用热部署
     */
    private volatile boolean hotDeployEnabled = false;

    /**
     * 构造函数
     * 知识点：URLClassLoader 需要 URL[] 和父类加载器
     *
     * @param webappRoot Web 应用根目录
     * @param parent     父类加载器
     */
    public WebappClassLoader(File webappRoot, ClassLoader parent) throws Exception {
        super(buildURLs(webappRoot), parent);
        this.webappRoot = webappRoot;
        this.classesDir = new File(webappRoot, "WEB-INF");
        logger.info("创建 WebappClassLoader: {}", webappRoot.getAbsolutePath());
    }

    /**
     * 构建类加载器的 URL 数组
     * 知识点：
     * 1. WEB-INF/classes 目录
     * 2. WEB-INF/lib/*.jar 文件
     *
     * @param webappRoot Web 应用根目录
     * @return URL 数组
     */
    private static URL[] buildURLs(File webappRoot) throws Exception {
        List<URL> urls = new ArrayList<>();

        // 1. 添加 WEB-INF/classes 目录
        // File classesDir = new File(webappRoot, "WEB-INF/classes");
        File classesDir = new File(webappRoot, "WEB-INF");
        if (classesDir.exists() && classesDir.isDirectory()) {
            urls.add(classesDir.toURI().toURL());
        }

        // 2. 添加 WEB-INF/lib 目录下的所有 JAR 文件
        File libDir = new File(webappRoot, "WEB-INF/lib");
        if (libDir.exists() && libDir.isDirectory()) {
            File[] jarFiles = libDir.listFiles((dir, name) -> name.endsWith(".jar"));
            if (jarFiles != null) {
                for (File jarFile : jarFiles) {
                    urls.add(jarFile.toURI().toURL());
                }
            }
        }

        return urls.toArray(new URL[0]);
    }

    /**
     * 重写 loadClass 方法
     * 知识点：打破双亲委派模型
     *
     * 实现策略：
     * 1. 检查是否已加载
     * 2. 尝试自己加载（打破双亲委派）
     * 3. 如果加载失败，委托给父类加载器
     *
     * 面试要点：
     * - 为什么要打破双亲委派：实现类隔离和热部署
     * - 什么类需要打破：应用类，不是系统类
     * - 如何判断系统类：包名以 java.、javax.、sun. 开头
     *
     * @param name    类名
     * @param resolve 是否解析
     * @return Class 对象
     */
    @Override
    public Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            // 1. 检查是否已加载
            // 知识点：findLoadedClass 是 ClassLoader 的方法，用于检查类是否已加载
            Class<?> clazz = findLoadedClass(name);
            if (clazz != null) {
                if (resolve) {
                    resolveClass(clazz);
                }
                return clazz;
            }

            // 2. 判断是否为系统类（Java 核心类）
            // 知识点：系统类必须由父类加载器加载，不能打破双亲委派
            // 避免出现 java.lang.SecurityException: Prohibited package name
            if (isSystemClass(name)) {
                try {
                    clazz = getParent().loadClass(name);
                    if (resolve) {
                        resolveClass(clazz);
                    }
                    return clazz;
                } catch (ClassNotFoundException e) {
                    // 父类加载器无法加载，继续尝试自己加载
                }
            }

            // 3. 打破双亲委派：先尝试自己加载
            // 知识点：这是与标准 ClassLoader 的主要区别
            try {
                clazz = findClass(name);
                if (resolve) {
                    resolveClass(clazz);
                }
                logger.debug("成功加载类: {}", name);
                return clazz;
            } catch (ClassNotFoundException e) {
                // 自己无法加载，委托给父类加载器
            }

            // 4. 委托给父类加载器
            clazz = getParent().loadClass(name);
            if (resolve) {
                resolveClass(clazz);
            }
            return clazz;
        }
    }

    /**
     * 判断是否为系统类
     * 知识点：系统类必须由父类加载器加载
     *
     * @param name 类名
     * @return true 表示系统类
     */
    private boolean isSystemClass(String name) {
        return name.startsWith("java.") ||
                name.startsWith("javax.") ||
                name.startsWith("sun.") ||
                name.startsWith("org.slf4j.") ||
                name.startsWith("ch.qos.logback.") ||
                name.startsWith("com.minitomcat.servlet.") ||
                name.startsWith("com.minitomcat.util.");
    }

    /**
     * 重写 findClass 方法
     * 知识点：从文件系统加载类字节码
     *
     * @param name 类名
     * @return Class 对象
     */
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            // 1. 将类名转换为文件路径
            // 例如：com.example.Hello -> com/example/Hello.class
            String classFilePath = name.replace('.', '/') + ".class";

            // 2. 读取类文件字节码
            byte[] classData = loadClassData(classFilePath);
            if (classData == null) {
                throw new ClassNotFoundException(name);
            }

            // 3. 调用 defineClass 将字节码转换为 Class 对象
            // 知识点：defineClass 是 ClassLoader 的核心方法
            return defineClass(name, classData, 0, classData.length);

        } catch (IOException e) {
            throw new ClassNotFoundException(name, e);
        }
    }

    /**
     * 加载类文件的字节码
     * 知识点：从 WEB-INF/classes 目录读取 .class 文件
     *
     * @param classFilePath 类文件路径
     * @return 字节数组
     */
    private byte[] loadClassData(String classFilePath) throws IOException {
        File classFile = new File(classesDir, classFilePath);
        if (!classFile.exists() || !classFile.isFile()) {
            return null;
        }

        try (InputStream in = new FileInputStream(classFile);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            return out.toByteArray();
        }
    }

    /**
     * 启用热部署
     */
    public void enableHotDeploy() {
        this.hotDeployEnabled = true;
        logger.info("热部署已启用: {}", webappRoot.getName());
    }

    /**
     * 禁用热部署
     */
    public void disableHotDeploy() {
        this.hotDeployEnabled = false;
        logger.info("热部署已禁用: {}", webappRoot.getName());
    }

    /**
     * 检查热部署是否启用
     *
     * @return true 表示启用
     */
    public boolean isHotDeployEnabled() {
        return hotDeployEnabled;
    }

    /**
     * 获取 Web 应用根目录
     *
     * @return Web 应用根目录
     */
    public File getWebappRoot() {
        return webappRoot;
    }

    @Override
    public String toString() {
        return "WebappClassLoader{" +
                "webapp='" + webappRoot.getName() + '\'' +
                ", hotDeploy=" + hotDeployEnabled +
                '}';
    }
}
