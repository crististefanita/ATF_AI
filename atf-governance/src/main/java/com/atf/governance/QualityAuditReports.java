package com.atf.governance;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

    static Element xml(Path file, String rootName) throws Exception {
        DocumentBuilderFactory parser = DocumentBuilderFactory.newInstance();
        parser.setNamespaceAware(true);
        parser.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        parser.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        parser.setFeature("http://xml.org/sax/features/external-general-entities", false);
        parser.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        parser.setXIncludeAware(false);
        parser.setExpandEntityReferences(false);
        parser.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        parser.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Element root;
        try {
            javax.xml.parsers.DocumentBuilder builder = parser.newDocumentBuilder();
            builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler());
            root = builder.parse(file.toFile()).getDocumentElement();
        } catch (Exception malformed) {
            throw new java.io.IOException("QUALITY-XML: Repair hint: Restore complete, well-formed native XML without external entities. Owner: docs/quality/Static_Analysis.md. Preserve the original report and producer log.", malformed);
        }
        QualityAuditInputs.require(rootName.equals(root.getLocalName()), "QUALITY-XML", "Restore the expected native " + rootName + " report: " + file.getFileName());
        return root;
    }

    static List<Element> nodes(Element root, String name) throws Exception {
        NodeList nodes = root.getElementsByTagNameNS("*", name);
        List<Element> result = new ArrayList<>();
        for (int index = 0; index < nodes.getLength(); index++) {
            Element child = (Element) nodes.item(index);
            QualityAuditInputs.require(java.util.Objects.equals(root.getNamespaceURI(), child.getNamespaceURI()),
                    "QUALITY-XML", "Keep native observation elements in their report namespace.");
            result.add(child);
        }
        return result;
    }

    private static List<Element> children(Element root, String name) throws Exception {
        List<Element> result = new ArrayList<>();
        NodeList nodes = root.getChildNodes();
        for (int index = 0; index < nodes.getLength(); index++) {
            if (nodes.item(index) instanceof Element && name.equals(nodes.item(index).getLocalName())) {
                Element child = (Element) nodes.item(index);
                QualityAuditInputs.require(java.util.Objects.equals(root.getNamespaceURI(), child.getNamespaceURI()),
                        "QUALITY-XML", "Keep native observation elements in their report namespace.");
                result.add(child);
            }
        }
        return result;
    }

    static int integer(Element root, String attribute) throws Exception {
        String text = root.getAttribute(attribute);
        QualityAuditInputs.require(text.matches("[0-9]+"), "QUALITY-XML", "Keep explicit nonnegative native totals for " + attribute);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException overflow) {
            throw new java.io.IOException("QUALITY-XML: Repair hint: Restore native totals within the supported integer range. Owner: docs/quality/Static_Analysis.md.", overflow);
        }
    }

    static Map<String, Object> analyzer(String tool, String module, Path nativeFile, QualityAuditInputs source) throws Exception {
        String rootName = Map.of("spotbugs", "BugCollection", "pmd", "pmd", "cpd", "pmd-cpd", "checkstyle", "checkstyle").get(tool);
        Element root = xml(nativeFile, rootName);
        String namespace = Map.of("spotbugs", "", "checkstyle", "", "pmd", "http://pmd.sourceforge.net/report/2.0.0",
                "cpd", "https://pmd-code.org/schema/cpd-report").get(tool);
        QualityAuditInputs.require(namespace.equals(root.getNamespaceURI() == null ? "" : root.getNamespaceURI()),
                "QUALITY-XML", "Use the reviewed native report namespace for " + tool);
        String version = root.getAttribute("cpd".equals(tool) ? "pmdVersion" : "version");
        QualityAuditInputs.require(version.matches("[0-9]+(?:\\.[0-9]+)+"), "QUALITY-ENGINE", "Retain the native analyzer engine version.");
        for (String error : List.of("error", "configerror", "fileerror", "Error", "MissingClass")) {
            if (!"checkstyle".equals(tool) || !"error".equals(error)) {
                QualityAuditInputs.require(nodes(root, error).isEmpty(), "QUALITY-PROCESSING", "Resolve native processing diagnostics in " + module + '/' + tool);
            }
        }
        List<Map<String, Object>> findings = new ArrayList<>();
        if ("spotbugs".equals(tool)) {
            Set<String> bytecode = nodes(root, "Jar").stream().map(Element::getTextContent).map(text -> Path.of(text).toAbsolutePath().normalize().toString()).collect(Collectors.toSet());
            QualityAuditInputs.require(bytecode.contains(source.root.resolve(module + "/target/classes").toString())
                    && bytecode.contains(source.root.resolve(module + "/target/test-classes").toString()),
                    "QUALITY-COVERAGE", "Include both production and test bytecode in the native SpotBugs project.");
            List<Element> errors = nodes(root, "Errors"), summaries = nodes(root, "FindBugsSummary");
            QualityAuditInputs.require(errors.size() == 1 && integer(errors.get(0), "errors") == 0
                    && integer(errors.get(0), "missingClasses") == 0, "QUALITY-PROCESSING", "Require complete SpotBugs class resolution and zero processing errors.");
            for (Element bug : nodes(root, "BugInstance")) {
                List<Element> direct = children(bug, "SourceLine");
                Element type = first(bug, "Class");
                Element line = direct.stream().filter(item -> "true".equals(item.getAttribute("primary"))).findFirst()
                        .orElse(direct.isEmpty() ? first(bug, "SourceLine") : direct.get(0));
                add(findings, source, module, bug.getAttribute("type"), line.getAttribute("sourcepath"), type.getAttribute("classname"),
                        line.getAttribute("start"), first(bug, "LongMessage").getTextContent());
                findings.get(findings.size() - 1).put("locationKind", direct.isEmpty() ? "CLASS_OR_MEMBER_CONTEXT" : "DIRECT_SOURCE_LINE");
            }
            QualityAuditInputs.require(summaries.size() == 1 && integer(summaries.get(0), "total_bugs") == findings.size(),
                    "QUALITY-XML", "Reconcile SpotBugs summary and individual observations.");
        } else if ("cpd".equals(tool)) {
            Set<String> scanned = new LinkedHashSet<>();
            for (Element file : children(root, "file")) {
                QualityAuditInputs.require(scanned.add(source.source(module, file.getAttribute("path"), "")),
                        "QUALITY-COVERAGE", "Preserve one native inventory entry per input file.");
            }
            QualityAuditInputs.require(scanned.equals(javaSources(source, module)), "QUALITY-COVERAGE", "Reconcile CPD's input-file inventory with frozen main/test Java inputs.");
            for (Element duplicate : nodes(root, "duplication")) {
                List<Map<String, Object>> occurrences = new ArrayList<>();
                for (Element file : children(duplicate, "file")) {
                    String relative = source.source(module, file.getAttribute("path"), "");
                    occurrences.add(QualityAuditInputs.row("path", relative, "line", integer(file, "line"), "sourceSha256", source.files.get(relative)));
                }
                QualityAuditInputs.require(occurrences.size() >= 2 && occurrences.stream().map(item -> item.get("path") + ":" + item.get("line")).distinct().count() == occurrences.size()
                        && integer(duplicate, "tokens") >= 100, "QUALITY-XML", "Preserve the reviewed CPD threshold and distinct occurrence pairs.");
                findings.add(QualityAuditInputs.row("rule", "CPD_DUPLICATION", "tokens", integer(duplicate, "tokens"), "occurrences", occurrences));
            }
        } else {
            Set<String> scanned = new LinkedHashSet<>();
            for (Element file : nodes(root, "file")) {
                String relative = source.source(module, file.getAttribute("name"), "");
                QualityAuditInputs.require(scanned.add(relative), "QUALITY-COVERAGE", "Preserve one native inventory entry per input file.");
                for (Element finding : children(file, "checkstyle".equals(tool) ? "error" : "violation")) {
                    add(findings, source, module, finding.getAttribute("checkstyle".equals(tool) ? "source" : "rule"),
                            file.getAttribute("name"), "", finding.getAttribute("checkstyle".equals(tool) ? "line" : "beginline"),
                            "checkstyle".equals(tool) ? finding.getAttribute("message") : finding.getTextContent().strip());
                }
            }
            if ("checkstyle".equals(tool)) {
                QualityAuditInputs.require(scanned.equals(javaSources(source, module)), "QUALITY-COVERAGE", "Reconcile Checkstyle's input-file inventory with frozen main/test Java inputs.");
            } else {
                QualityAuditInputs.require(!root.getAttribute("timestamp").isBlank(), "QUALITY-XML", "Retain the PMD native execution timestamp; an empty root alone cannot qualify a producer.");
            }
        }
        return QualityAuditInputs.row("tool", tool, "module", module, "engineVersion", version, "observations", findings.size(), "findings", findings,
                "suppressedObservations", "pmd".equals(tool) ? nodes(root, "suppressedviolation").size() : 0);
    }

    private static Set<String> javaSources(QualityAuditInputs source, String module) {
        return source.files.keySet().stream().filter(file -> file.startsWith(module + "/src/") && file.endsWith(".java")
                && (file.contains("/src/main/java/") || file.contains("/src/test/java/"))).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static Element first(Element root, String name) throws Exception {
        List<Element> selected = nodes(root, name);
        QualityAuditInputs.require(!selected.isEmpty(), "QUALITY-XML", "Keep the native " + name + " observation context.");
        return selected.get(0);
    }

    private static void add(List<Map<String, Object>> findings, QualityAuditInputs source, String module, String rule,
                            String file, String type, String line, String message) throws Exception {
        String relative = source.source(module, file, type);
        QualityAuditInputs.require(!rule.isBlank() && !message.isBlank(), "QUALITY-XML", "Keep native rule IDs and observation messages.");
        findings.add(QualityAuditInputs.row("rule", rule, "path", relative, "line", line, "message", message,
                "sourceSet", relative.contains("/src/test/") ? "test" : "main", "sourceSha256", source.files.get(relative)));
    }

    static Map<String, Object> governance(Path nativeFile, Set<String> expected) throws Exception {
        Element suite = xml(nativeFile, "testsuite");
        int total = integer(suite, "tests"), failed = integer(suite, "failures"), errors = integer(suite, "errors"), skipped = integer(suite, "skipped");
        List<Element> cases = nodes(suite, "testcase");
        Set<String> identities = new LinkedHashSet<>();
        int observedFailed = 0, observedErrors = 0, observedSkipped = 0;
        for (Element item : cases) {
            identities.add(item.getAttribute("classname") + '#' + item.getAttribute("name"));
            observedFailed += nodes(item, "failure").size();
            observedErrors += nodes(item, "error").size();
            observedSkipped += nodes(item, "skipped").size();
        }
        QualityAuditInputs.require(total > 0 && total == cases.size() && identities.size() == total && identities.equals(expected)
                && failed == observedFailed && errors == observedErrors && skipped == observedSkipped,
                "QUALITY-NATIVE-TESTS", "Execute every pinned audit governance method exactly once and reconcile actual native testcase totals.");
        return QualityAuditInputs.row("status", failed + errors + skipped == 0 ? "PASSED" : "GOVERNANCE_FAILED", "tests", total,
                "failures", failed, "errors", errors, "skipped", skipped, "identities", identities);
    }
}
