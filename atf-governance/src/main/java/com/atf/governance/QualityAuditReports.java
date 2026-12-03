package com.atf.governance;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Reads native diagnostics without converting findings into test results. */
final class QualityAuditReports {
    static final List<String> GOVERNANCE_CLASSES = List.of("com.atf.governance.StaticAnalysisGovernanceTest",
            "com.atf.governance.ArchitectureBytecodeGovernanceTest", "com.atf.governance.QualityAuditGovernanceTest");
    private QualityAuditReports() { }

    static Map<String, Object> analyzer(String tool, String module, Path nativeFile, QualityAuditInputs source) throws Exception {
        Set<String> sources = javaSources(source, module);
        var profile = new atf.governance.reports.NativeAnalyzerReports.Profile(sources,
                Set.of(source.root.resolve(module + "/target/classes").toString(), source.root.resolve(module + "/target/test-classes").toString()),
                source.files, 100, (file, type) -> source.source(module, file, type),
                sources.stream().collect(Collectors.toMap(file -> file,
                        file -> file.contains("/src/test/") ? "test" : "main")));
        try {
            var result = new java.util.LinkedHashMap<>(atf.governance.reports.NativeAnalyzerReports.read(tool, nativeFile, profile));
            result.put("module", module);
            return result;
        } catch (atf.governance.reports.NativeXmlReports.InvalidReport invalid) { throw localFailure(invalid); }
    }

    private static Set<String> javaSources(QualityAuditInputs source, String module) {
        return source.files.keySet().stream().filter(file -> file.startsWith(module + "/src/") && file.endsWith(".java")
                && (file.contains("/src/main/java/") || file.contains("/src/test/java/"))).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    static Map<String, Object> governance(Path nativeFile, Set<String> expected) throws Exception {
        try {
            var result = new java.util.LinkedHashMap<>(atf.governance.reports.NativeTestReports.read(nativeFile, expected));
            if ("FAILED".equals(result.get("status"))) result.put("status", "GOVERNANCE_FAILED");
            return result;
        } catch (atf.governance.reports.NativeXmlReports.InvalidReport invalid) { throw localFailure(invalid); }
    }

    private static java.io.IOException localFailure(atf.governance.reports.NativeXmlReports.InvalidReport invalid) {
        return new java.io.IOException(invalid.getMessage().replace("REPORT-", "QUALITY-")
                + ". Repair hint: Restore the original native report, source binding and reviewed inventory. Owner: docs/quality/Static_Analysis.md.", invalid);
    }
}
