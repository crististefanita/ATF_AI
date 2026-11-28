package com.support.contract.ids;

import com.support.contract.ids.AtfSourcePaths;
import org.testng.Assert;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Shared source observations for owned module checks; available only in the Core tests classifier. */
public final class UiEngineContractSourceSupport {
    public static final Path MAIN_UI_ROOT = AtfSourcePaths.MAIN_UI_ROOT;
    public static final Path UI_ENGINE_ROOT = AtfSourcePaths.MAIN_UI_CORE_ROOT.resolve("engine");
    public static final Path UI_RUNTIME_ROOT = AtfSourcePaths.MAIN_UI_CORE_ROOT.resolve("runtime");
    public static final Path UI_SUPPORT_ROOT = AtfSourcePaths.supportJavaPackage("com.ui.support");

    private UiEngineContractSourceSupport() {
    }

    public static boolean containsStepLoggerReference(Path source) {
        try {
            String content = Files.readString(source);
            return content.contains("import com.reporting.StepLogger")
                    || content.contains("StepLogger.");
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read UI engine source: " + source, failure);
        }
    }

    public static boolean hasBrowserSpecificImport(Path source) {
        try {
            String content = Files.readString(source);
            return content.contains("import com.microsoft.playwright.")
                    || content.contains("import org.openqa.selenium.");
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read Java source: " + source, failure);
        }
    }

    public static boolean isUiEnginePackage(Path source) {
        String normalized = AtfSourcePaths.unixPath(source);
        return normalized.contains("/com/ui/engine/");
    }

    public static void assertSourceContains(Path source, String token) throws IOException {
        Assert.assertTrue(
                Files.readString(source).contains(token),
                "Expected " + source + " to contain token: " + token
        );
    }

    public static long directJavaClassCount(Path packageRoot) throws IOException {
        try (java.util.stream.Stream<Path> files = Files.list(packageRoot)) {
            return files
                    .filter(AtfSourcePaths::isJavaSource)
                    .count();
        }
    }

    public static Path uiPath(String first, String... more) {
        return MAIN_UI_ROOT.resolve(Path.of(first, more));
    }

    public static Path uiEngineSource(String classNameSuffix) {
        return AtfSourcePaths.mainJava(AtfSourcePaths.UI_CORE_PACKAGE + ".engine." + classNameSuffix);
    }
}
