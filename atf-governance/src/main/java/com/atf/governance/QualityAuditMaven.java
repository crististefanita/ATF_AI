package com.atf.governance;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Internal process bootstrap: path data travels through UTF-8, not native argument decoding. */
public final class QualityAuditMaven {
    private QualityAuditMaven() { }

    static Properties read(Path file) throws Exception {
        Properties values = new Properties();
        try (java.io.Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            values.load(reader);
        }
        return values;
    }

    public static void main(String[] args) throws Exception {
        Properties values = read(Path.of(args[0]));
        for (String key : List.of("maven.home", "classworlds.conf", "maven.multiModuleProjectDirectory", "java.io.tmpdir")) {
            System.setProperty(key, values.getProperty(key));
        }
        int count = Integer.parseInt(values.getProperty("argument.count"));
        String[] arguments = new String[count];
        for (int index = 0; index < count; index++) {
            arguments[index] = values.getProperty("argument." + index);
        }
        URL boot = Path.of(values.getProperty("boot.jar")).toUri().toURL();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{boot}, ClassLoader.getSystemClassLoader())) {
            Thread.currentThread().setContextClassLoader(loader);
            Class<?> launcher = Class.forName("org.codehaus.plexus.classworlds.launcher.Launcher", true, loader);
            launcher.getMethod("main", String[].class).invoke(null, (Object) arguments);
        }
    }
}
