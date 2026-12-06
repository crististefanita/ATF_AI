package com.atf.governance;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.tests.ReviewedTestMethods.AnnotationUse;
import atf.governance.jvm.tests.ReviewedTestMethods.MethodDeclaration;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ParenthesizedTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TryTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import org.w3c.dom.Element;
import com.sun.source.util.TreeScanner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Structural guards complement native and browser behavior tests. */
public final class FrameworkArchitectureRules {
    public static final String UI_SPI = "com.ui.engine.UiEngineProvider";
    public static final String REPORTING_SPI = "com.reporting.spi.ReportingBackend";
    public static final List<String> MAINTAINED_SUITES = List.of(
            "framework-local.xml", "framework-aggregate.xml", "framework-browser.xml",
            "framework-api.xml", "framework-ui.xml", "framework-reporting.xml", "framework-governance.xml");
    public static final Map<String, List<String>> OWNED_SUITES = Map.of(
            "atf-core", List.of("framework-local.xml"),
            "atf-api", List.of("framework-local.xml", "framework-api.xml"),
            "atf-playwright", List.of("framework-local.xml", "framework-browser.xml"),
            "atf-selenium", List.of("framework-local.xml", "framework-browser.xml"),
            "atf-reporting", List.of("framework-local.xml", "framework-browser.xml", "framework-reporting.xml", "framework-aggregate.xml"),
            "atf-governance", List.of("framework-governance.xml"),
            "atf-tests", List.of("framework-local.xml", "framework-browser.xml", "framework-ui.xml"));
    // Exact manual-only exclusions: additions and removals require an explicit policy review.
    public static final Map<String, String> SUITE_EXEMPTIONS = Map.ofEntries(
            Map.entry("com.api.tests.PositiveUserTests", "manual live API writes"),
            Map.entry("com.api.tests.EndToEndUserLifecycleTests", "manual live API lifecycle"),
            Map.entry("com.api.tests.NegativeUserTests", "manual live API writes"),
            Map.entry("com.api.tests.lifecycle.BeforeClass_BeforeMethod_Test", "manual live API lifecycle"),
            Map.entry("com.api.tests.lifecycle.BeforeClassMethod_After", "manual live API lifecycle"),
            Map.entry("com.api.tests.lifecycle.BeforeTest_BeforeMethod_Test", "manual live API lifecycle"),
            Map.entry("com.api.tests.lifecycle.BeforeTest_TestOne_AfterTest", "manual live API lifecycle"),
            Map.entry("com.api.tests.lifecycle.BeforeTestOne_TestOne", "manual live API lifecycle"),
            Map.entry("com.api.tests.lifecycle.BeforeTestOne_TestTwo", "manual live API lifecycle"),
            Map.entry("com.ui.tests.RegistrationTests", "manual live browser journey"),
            Map.entry("com.ui.tests.AccountAuthenticatedAreaTests", "manual authenticated browser journey"),
            Map.entry("com.ui.tests.ProfileContactAddressMemoryTests", "manual authenticated browser journey"),
            Map.entry("com.reporting.contract.failurefixtures.AfterMethodFailureFixture", "nested failure fixture"),
            Map.entry("com.reporting.contract.failurefixtures.BeforeMethodFailureFixture", "nested failure fixture"),
            Map.entry("com.reporting.contract.failurefixtures.LongReferenceFailureSignatureFixture", "nested failure fixture"),
            Map.entry("com.reporting.contract.failurefixtures.RepeatedHttpStatusFailureSignatureFixture", "nested failure fixture"),
            Map.entry("com.reporting.contract.failurefixtures.TestBodyFailureFixture", "nested failure fixture"));
    private static final Pattern PACKAGE = Pattern.compile("\\bpackage\\s+([\\w$]+(?:\\s*\\.\\s*[\\w$]+)*)\\s*;");
    private static final Pattern IMPORT = Pattern.compile("\\bimport\\s+(?:static\\s+)?([\\w$]+(?:\\s*\\.\\s*(?:[\\w$]+|\\*))*)\\s*;");
    private static final Pattern QUALIFIED = Pattern.compile("[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*"
            + "(?:\\s*\\.\\s*[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*)+");
    private static final List<String> SDKS = List.of(
            "org.openqa.selenium", "com.microsoft.playwright", "com.aventstack.extentreports", "io.qameta.allure", "io.restassured", "org.mockito");
    private static final Set<String> COMPATIBILITY_SUPPORT = Set.of(
            "com.ui.support.actions.UIActions", "com.ui.support.actions.UiActionStep",
            "com.ui.support.actions.UiActionWait", "com.ui.support.actions.UiInteractionActions",
            "com.ui.support.actions.UiNavigationActions", "com.ui.support.actions.UiReadActions",
            "com.ui.support.actions.UiNetworkActions", "com.ui.support.wait.WaitUtils");
    public static final Set<String> PAUSE_OWNERS = Set.of(
            "atf-api/src/main/java/com/api/utils/ApiSleeper.java",
            "atf-core/src/main/java/com/ui/wait/UiSleeper.java",
            "atf-core/src/main/java/com/support/contract/wait/AtfTestWaiter.java");
    public static final String CONSOLE_OWNER = "atf-core/src/main/java/com/reporting/utils/ConsoleLogger.java";

    private FrameworkArchitectureRules() { }

    /** Structural JDK-call ownership and catch policy; behavioral wait tests provide independent evidence. */
    public static List<String> validateExecution(Path root) throws Exception {
        List<String> violations = new ArrayList<>();
        Set<String> observedPauses = new HashSet<>();
        Set<String> observedConsoles = new HashSet<>();
        List<Path> executionSources = new ArrayList<>();
        for (String module : GovernanceFiles.MODULES) {
            if (Set.of("atf-tests", "atf-governance").contains(module)) continue;
            executionSources.addAll(GovernanceFiles.files(root.resolve(module).resolve("src/main/java"), ".java"));
        }
        if (!executionSources.isEmpty()) try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, executionSources)) {
            for (var selected : context.sources()) {
                Path file = selected.path();
                String source = GovernanceFiles.relative(root, file);
                for (String event : JavaTypeReferences.executionPolicyEvents(selected.facts().tree())) {
                    if (event.equals("PAUSE")) {
                        observedPauses.add(source);
                        if (!PAUSE_OWNERS.contains(source)) violations.add(source + ": EXECUTION-PAUSE use the owned API/UI/contract sleeper");
                    } else if (event.equals("CONSOLE")) {
                        observedConsoles.add(source);
                        if (!source.equals(CONSOLE_OWNER)) violations.add(source + ": EXECUTION-CONSOLE route raw console access through ConsoleLogger");
                    } else if (event.equals("INTERRUPT-RESTORE")) {
                        violations.add(source + ": EXECUTION-INTERRUPT restore the current thread flag directly in InterruptedException handling");
                    }
                }
            }
        }
        for (String owner : PAUSE_OWNERS) {
            if (!observedPauses.contains(owner)) violations.add(owner + ": EXECUTION-OWNER-STALE reviewed pause owner no longer contains a recognized pause");
        }
        if (!observedConsoles.contains(CONSOLE_OWNER)) violations.add(CONSOLE_OWNER + ": EXECUTION-OWNER-STALE reviewed console owner no longer accesses a raw channel");
        return violations.stream().distinct().collect(Collectors.toList());
    }

    /** Explicit TestNG gates must not silently omit regressions or start live application writes. */
    public static List<String> validateSuites(Path root) throws Exception {
        List<String> violations = new ArrayList<>();
        Set<String> executable = executableTests(root, violations);
        Map<String, Set<String>> selections = new LinkedHashMap<>();
        for (String owner : GovernanceFiles.MODULES) {
            Path suiteRoot = root.resolve(owner).resolve("src/test/resources/suites");
            for (Path file : GovernanceFiles.files(suiteRoot, ".xml")) {
                if (!OWNED_SUITES.get(owner).contains(file.getFileName().toString()))
                    violations.add(GovernanceFiles.relative(root, file) + ": SUITE-UNDECLARED update the explicit module suite policy");
            }
        }
        for (String owner : GovernanceFiles.MODULES) for (String suiteName : OWNED_SUITES.get(owner)) {
            String name = owner + '/' + suiteName;
            Path file = root.resolve(owner).resolve("src/test/resources/suites").resolve(suiteName);
            Set<String> selected = new LinkedHashSet<>();
            selections.put(name, selected);
            if (!Files.isRegularFile(file)) {
                violations.add(name + ": SUITE-MISSING maintained suite must exist");
                continue;
            }
            Element suite = suite(file);
            if (!"suite".equals(suite.getTagName())) violations.add(name + ": SUITE-XML expected TestNG suite root");
            for (String filter : List.of("packages", "methods", "groups", "method-selectors", "suite-files")) {
                if (suite.getElementsByTagName(filter).getLength() != 0) {
                    violations.add(name + ": SUITE-FILTER use explicit unfiltered class selections: " + filter);
                }
            }
            org.w3c.dom.NodeList tests = suite.getElementsByTagName("test");
            for (int i = 0; i < tests.getLength(); i++) {
                if ("false".equalsIgnoreCase(((Element) tests.item(i)).getAttribute("enabled"))) {
                    violations.add(name + ": SUITE-FILTER maintained test partition must not be disabled");
                }
            }
            org.w3c.dom.NodeList classes = suite.getElementsByTagName("class");
            for (int i = 0; i < classes.getLength(); i++) {
                String type = ((Element) classes.item(i)).getAttribute("name").strip();
                if (!selected.add(type)) violations.add(name + ": SUITE-DUPLICATE " + type);
                if (!executable.contains(type)) violations.add(name + ": SUITE-CLASS no concrete top-level TestNG test: " + type);
                if (!Files.isRegularFile(root.resolve(owner).resolve("src/test/java").resolve(type.replace('.', '/') + ".java")))
                    violations.add(name + ": SUITE-OWNER select annotated classes from " + owner + "; observed " + type);
                if (SUITE_EXEMPTIONS.containsKey(type)) {
                    violations.add(name + ": SUITE-OPT-IN " + type + " is " + SUITE_EXEMPTIONS.get(type));
                }
            }
            if (selected.isEmpty()) violations.add(name + ": SUITE-EMPTY maintained gate must execute a class");
        }
        for (String type : SUITE_EXEMPTIONS.keySet()) {
            if (!executable.contains(type)) violations.add("SUITE-EXEMPTION-STALE remove or correct absent executable test: " + type);
        }
        Set<String> primary = new LinkedHashSet<>();
        for (Map.Entry<String, Set<String>> entry : selections.entrySet()) {
            if (entry.getKey().endsWith("/framework-local.xml") || entry.getKey().endsWith("/framework-browser.xml")
                    || entry.getKey().endsWith("/framework-governance.xml")) primary.addAll(entry.getValue());
        }
        for (String type : executable) {
            if (!SUITE_EXEMPTIONS.containsKey(type) && !primary.contains(type)) {
                violations.add("SUITE-OMISSION " + type + " must belong to local or browser acceptance");
            }
            if (type.startsWith("com.atf.governance.") && !selections.get("atf-governance/framework-governance.xml").contains(type)) {
                violations.add("SUITE-GOVERNANCE " + type + " must execute in the default governance gate");
            }
        }
        if (!selections.get("atf-reporting/framework-local.xml").equals(selections.get("atf-reporting/framework-aggregate.xml"))) {
            violations.add("SUITE-AGGREGATE reporting aggregate must retain exactly its owned default local class inventory");
        }
        return violations;
    }

    private static Element suite(Path file) throws Exception {
        return atf.governance.xml.XmlDocuments.parse(file, atf.governance.xml.XmlDocuments.DtdPolicy.INERT).getDocumentElement();
    }

    public static Set<String> executableTests(Path root, List<String> violations) throws Exception {
        List<Path> sources = new ArrayList<>();
        for (String module : GovernanceFiles.MODULES)
            sources.addAll(GovernanceFiles.files(root.resolve(module).resolve("src/test/java"), ".java"));
        Set<String> executable = new LinkedHashSet<>();
        if (sources.isEmpty()) {
            violations.add("SUITE-SOURCE verification source inventory must not be empty");
            return executable;
        }
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, sources)) {
            Set<String> vocabulary = TestNgSourceProjection.vocabulary(context);
            for (var selected : context.sources()) {
                for (var type : TestNgSourceProjection.selectedClasses(selected.facts(), vocabulary)) {
                    String owner = type.declaration().qualifiedName();
                    executable.add(owner);
                    if (SUITE_EXEMPTIONS.containsKey(owner)) continue;
                    String location = GovernanceFiles.relative(root, Path.of(selected.facts().tree().getSourceFile().toUri()));
                    validateTestEnabled(type.declaration().annotations(), location, owner, violations);
                    for (var method : type.methods()) {
                        validateTestEnabled(method.annotations(), location, owner + '#' + method.name(), violations);
                    }
                }
            }
        } catch (atf.governance.jvm.JavaSourceContext.AnalysisException invalid) {
            for (var problem : invalid.problems()) violations.add("SUITE-SOURCE " + problem.file() + ':' + problem.line() + ": " + problem.message());
        }
        return executable;
    }

    /** Maintained selection stays explicit; parse-only inspection does not resolve external constant values. */
    private static void validateTestEnabled(List<AnnotationUse> annotations, String location, String owner, List<String> violations) {
        for (AnnotationUse annotation : annotations) {
            if (!TestNgSourceProjection.testNg(annotation)) continue;
            for (ExpressionTree argument : annotation.arguments()) {
                if (!(argument instanceof AssignmentTree)) continue;
                AssignmentTree assignment = (AssignmentTree) argument;
                String attribute = assignment.getVariable().toString();
                Tree expression = unwrap(assignment.getExpression());
                Object literal = expression instanceof LiteralTree value ? value.getValue() : null;
                if (attribute.equals("enabled") && !Boolean.TRUE.equals(literal)) {
                    violations.add(location + ": SUITE-DISABLED " + owner
                            + " must omit enabled or explicitly use true; observed enabled=" + assignment.getExpression());
                }
                if (attribute.equals("invocationCount") && (!(literal instanceof Integer) || (Integer) literal <= 0)) {
                    violations.add(location + ": SUITE-INVOCATIONS " + owner
                            + " must omit invocationCount or use a positive integer literal; observed invocationCount=" + assignment.getExpression());
                }
            }
        }
    }

    /** Shared algorithms are loaded from their publication; only these exact compatibility facades keep old names. */
    public static List<String> validateSharedGovernance(Path root) throws Exception {
        List<Path> sources = new ArrayList<>();
        for (String module : GovernanceFiles.MODULES) for (String tree : List.of("main", "test"))
            sources.addAll(GovernanceFiles.files(root.resolve(module).resolve("src/" + tree + "/java"), ".java"));
        if (sources.isEmpty()) return List.of("SHARED-GOVERNANCE source inventory must not be empty");
        var facades = List.of(
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/QualityAudit.java"),
                        "com.atf.governance.QualityAudit", Set.of("atf.governance.maven.MavenAuditBootstrap")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/QualityAuditInputs.java"),
                        "com.atf.governance.QualityAuditInputs", Set.of("atf.governance.reports.NativeSourceLocations")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/TestMethodInventoryRules.java"),
                        "com.atf.governance.TestMethodInventoryRules", Set.of("atf.governance.jvm.tests.ReviewedTestMethods")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/QualityAuditReports.java"),
                        "com.atf.governance.QualityAuditReports", Set.of("atf.governance.reports.NativeAnalyzerReports",
                        "atf.governance.reports.NativeTestReports")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/DiagramStyleRules.java"),
                        "com.atf.governance.documentation.DiagramStyleRules", Set.of("atf.governance.markdown.MermaidGraph")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/JavaSourceScanner.java"),
                        "com.atf.governance.JavaSourceScanner", Set.of("atf.governance.jvm.JavaLexicalFacts")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/JavaTypeReferences.java"),
                        "com.atf.governance.JavaTypeReferences", Set.of("atf.governance.jvm.JavaSourceParser",
                        "atf.governance.jvm.references.ScopedJavaReferences", "atf.governance.jvm.references.JdkExecutionFacts")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/DocumentationEditionRules.java"),
                        "com.atf.governance.documentation.DocumentationEditionRules", Set.of("atf.governance.documentation.html.EditionFiles")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/DocumentationTranslationRules.java"),
                        "com.atf.governance.documentation.DocumentationTranslationRules", Set.of("atf.governance.documentation.html.TranslationProjection",
                        "atf.governance.documentation.html.TranslationReviewRules", "atf.governance.documentation.html.HtmlEditionRules")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/DocumentationReadabilityRules.java"),
                        "com.atf.governance.documentation.DocumentationReadabilityRules", Set.of("atf.governance.documentation.readability.ReadabilityRules")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java"),
                        "com.atf.governance.documentation.DocumentationPresentationRules", Set.of("atf.governance.documentation.diagram.DiagramPresentationRules",
                        "atf.governance.documentation.profiled.TechnologyOverviewRules")),
                new atf.governance.ownership.LegacyImplementationRules.Facade(
                        Path.of("atf-governance/src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java"),
                        "com.atf.governance.documentation.diagram.DiagramLegendRules", Set.of(
                        "atf.governance.documentation.diagram.WordLegendRules",
                        "atf.governance.documentation.profiled.DiagramSupportRules")));
        var profile = atf.governance.ownership.LegacyImplementationRules.Profile.consumer(facades);
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, sources)) {
            return atf.governance.ownership.LegacyImplementationRules.inspect(context, profile).stream()
                    .map(finding -> finding.file() + ":" + finding.line() + " SHARED-GOVERNANCE "
                            + finding.observed() + "; " + finding.hint()).collect(Collectors.toList());
        }
    }

    public static List<String> validate(Path root) throws Exception {
        List<String> violations = new ArrayList<>();
        Element parent = GovernanceFiles.pom(root.resolve("pom.xml"));
        String reactorVersion = GovernanceFiles.text(parent, "version", "");
        validateManagedVersions(parent, "pom.xml", reactorVersion, violations);
        validateReportingScope(parent, "pom.xml", violations);
        if (!"com.ai".equals(GovernanceFiles.text(parent, "groupId", ""))) {
            violations.add("pom.xml: PARENT-COORDINATE expected groupId com.ai");
        }
        if (!"atf-parent".equals(GovernanceFiles.text(parent, "artifactId", "")) || reactorVersion.isBlank()) {
            violations.add("pom.xml: PARENT-COORDINATE expected atf-parent and an explicit reactor version");
        }
        List<String> declared = GovernanceFiles.children(GovernanceFiles.child(parent, "modules"), "module")
                .stream().map(value -> value.getTextContent().strip()).collect(Collectors.toList());
        if (declared.size() != GovernanceFiles.MODULES.size() || !new HashSet<>(declared).equals(new HashSet<>(GovernanceFiles.MODULES))) {
            violations.add("pom.xml: MODULES expected exactly " + GovernanceFiles.MODULES + "; found " + declared);
        }
        if (!"pom".equals(GovernanceFiles.text(parent, "packaging", "jar"))) {
            violations.add("pom.xml: PARENT-PACKAGING must be pom");
        }
        for (Element context : configurations(parent)) {
            String location = "pom.xml" + profileLabel(parent, context) + ": ";
            if (!GovernanceFiles.children(GovernanceFiles.child(context, "dependencies"), "dependency").isEmpty()) {
                violations.add(location + "INHERITED-DEPENDENCIES put dependencies in their owner modules or dependencyManagement");
            }
            validateBuild(GovernanceFiles.child(context, "build"), location, violations);
        }
        if (!GovernanceFiles.files(root.resolve("src"), ".java").isEmpty()) {
            violations.add("src: ROOT-SOURCES keep all Java source in its owning module");
        }
        Map<String, Set<String>> graph = new LinkedHashMap<>();
        for (String module : GovernanceFiles.MODULES) {
            Path pom = root.resolve(module).resolve("pom.xml");
            graph.put(module, new LinkedHashSet<>());
            if (!Files.isRegularFile(pom)) {
                violations.add(module + "/pom.xml: MISSING-MODULE");
                continue;
            }
            validatePom(module, GovernanceFiles.pom(pom), reactorVersion, graph.get(module), violations);
        }
        for (var cycle : atf.governance.graph.DirectedGraphs.cycles(graph))
            violations.add("pom.xml: DEPENDENCY-CYCLE " + cycle.subList(0, cycle.size() - 1) + " -> " + cycle.get(cycle.size() - 1));
        validateSourceOwnership(root, violations);
        Path actionContract = root.resolve("atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java");
        if (Files.isRegularFile(actionContract)) for (String finding : JavaTypeReferences.actionLifecycleProblems(Files.readString(actionContract)))
            violations.add(GovernanceFiles.relative(root, actionContract) + ": " + finding);
        violations.addAll(validateSharedGovernance(root));
        return violations.stream().distinct().collect(Collectors.toList());
    }

    private static void validatePom(String module, Element pom, String reactorVersion, Set<String> reactorEdges, List<String> violations) {
        String location = module + "/pom.xml: ";
        validateReportingScope(pom, module + "/pom.xml", violations);
        if (!module.equals(GovernanceFiles.text(pom, "artifactId", ""))) {
            violations.add(location + "ARTIFACT expected " + module);
        }
        Element parent = GovernanceFiles.child(pom, "parent");
        if (!"com.ai".equals(GovernanceFiles.text(parent, "groupId", ""))
                || !"atf-parent".equals(GovernanceFiles.text(parent, "artifactId", ""))
                || !reactorVersion.equals(GovernanceFiles.text(parent, "version", ""))) {
            violations.add(location + "MODULE-PARENT expected com.ai:atf-parent:" + reactorVersion);
        }
        String ownVersion = GovernanceFiles.text(pom, "version", reactorVersion);
        if (!reactorVersion.equals(ownVersion)) {
            violations.add(location + "MODULE-VERSION inherit the reactor version " + reactorVersion + "; found " + ownVersion);
        }
        validateManagedVersions(pom, module + "/pom.xml", reactorVersion, violations);
        String release = GovernanceFiles.text(GovernanceFiles.child(pom, "properties"), "maven.compiler.release", "");
        if (!release.isEmpty() && !release.equals(module.equals("atf-governance") ? "21" : "11"))
            violations.add(location + "SDK-OWNERSHIP application modules target Java 11; only governance targets Java 21");
        if (!"com.ai".equals(GovernanceFiles.text(pom, "groupId", GovernanceFiles.text(parent, "groupId", "")))) {
            violations.add(location + "MODULE-COORDINATE expected groupId com.ai");
        }
        Map<String, String> expected = new LinkedHashMap<>();
        if ("atf-tests".equals(module)) {
            expected.put("atf-core", "compile");
            expected.put("atf-api", "compile");
            for (String candidate : List.of("atf-playwright", "atf-selenium", "atf-reporting")) expected.put(candidate, "test");
        } else if ("atf-governance".equals(module)) {
            for (String candidate : GovernanceFiles.MODULES) if (!Set.of(module, "atf-tests").contains(candidate)) expected.put(candidate, "test");
        } else if (!"atf-core".equals(module)) {
            expected.put("atf-core", "compile");
            if (module.equals("atf-reporting")) {
                expected.put("atf-playwright", "test");
                expected.put("atf-selenium", "test");
            }
        }
        for (Element context : configurations(pom)) {
            String contextLocation = module + "/pom.xml" + profileLabel(pom, context) + ": ";
            validateBuild(GovernanceFiles.child(context, "build"), contextLocation, violations);
            Map<String, String> internal = new LinkedHashMap<>();
            boolean sharedTests = false;
            for (Element dependency : GovernanceFiles.children(GovernanceFiles.child(context, "dependencies"), "dependency")) {
                String artifact = GovernanceFiles.text(dependency, "artifactId", "");
                String group = GovernanceFiles.text(dependency, "groupId", "");
                String scope = GovernanceFiles.text(dependency, "scope", "compile");
                if (artifact.contains("${") || group.contains("${")
                        && !group.equals("${project.groupId}") && !group.equals("${pom.groupId}")) {
                    violations.add(contextLocation + "DEPENDENCY-COORDINATE use explicit group/artifact identifiers for the static ownership inventory: " + group + ':' + artifact);
                }
                if (GovernanceFiles.MODULES.contains(artifact)) {
                    validateInternalVersion(dependency, contextLocation, reactorVersion, true, violations);
                    boolean ownGroup = group.equals("com.ai") || group.equals("${project.groupId}") || group.equals("${pom.groupId}");
                    if (!ownGroup) violations.add(contextLocation + "DEPENDENCY-COORDINATE expected com.ai:" + artifact + "; found " + group + ':' + artifact);
                    String classifier = GovernanceFiles.text(dependency, "classifier", "");
                    String type = GovernanceFiles.text(dependency, "type", "jar");
                    if (!classifier.isEmpty() || !type.equals("jar")) {
                        if (artifact.equals("atf-core") && classifier.equals("tests") && type.equals("test-jar")) {
                            if (sharedTests) violations.add(contextLocation + "TEST-SUPPORT-DEPENDENCY duplicate Core tests classifier");
                            sharedTests = true;
                        }
                        if (!artifact.equals("atf-core") || !classifier.equals("tests") || !type.equals("test-jar") || !scope.equals("test") || module.equals("atf-core"))
                            violations.add(contextLocation + "TEST-SUPPORT-DEPENDENCY only the Core tests classifier is shared, with type test-jar and test scope");
                        reactorEdges.add(artifact);
                        continue;
                    }
                    if (internal.put(artifact, scope) != null) violations.add(contextLocation + "DUPLICATE-DEPENDENCY " + artifact);
                    reactorEdges.add(artifact);
                    if (!scope.equals(expected.get(artifact))) {
                        violations.add(contextLocation + "DEPENDENCY-DIRECTION " + artifact + ':' + scope + " is outside " + expected);
                    }
                }
                if (group.equals("atf.api") && artifact.equals("atf-governance-kit") && !module.equals("atf-governance"))
                    violations.add(contextLocation + "SDK-OWNERSHIP the common governance library belongs only to atf-governance");
                if (group.equals("io.rest-assured") && !module.equals("atf-api"))
                    violations.add(contextLocation + "SDK-OWNERSHIP REST Assured dependencies belong to atf-api");
                if (group.equals("org.mockito") && !scope.equals("test"))
                    violations.add(contextLocation + "TEST-DEPENDENCY-SCOPE Mockito belongs only to the owning module's test classpath");
                if (module.equals("atf-api") && !Set.of("test", "provided").contains(scope)
                        && (group.startsWith("org.seleniumhq.selenium") || group.equals("com.microsoft.playwright")
                        || group.equals("com.aventstack") || group.equals("org.mockito") || group.startsWith("io.qameta.allure")))
                    violations.add(contextLocation + "API-DEPENDENCY reusable API consumers must not inherit browser, HTML backend or mock dependencies");
                if ("atf-core".equals(module) && (group.startsWith("org.seleniumhq.selenium")
                        || group.equals("com.microsoft.playwright") || group.equals("com.aventstack")
                        || group.startsWith("io.qameta.allure") || group.equals("io.rest-assured"))) {
                    violations.add(contextLocation + "CORE-SDK " + group + ':' + artifact + " belongs to its adapter");
                }
            }
            if (context == pom && !expected.equals(internal)) {
                violations.add(contextLocation + "DEPENDENCY-DIRECTION expected " + expected + "; found " + internal);
            }
        }
    }

    private static void validateManagedVersions(Element pom, String location, String reactorVersion, List<String> violations) {
        for (Element context : configurations(pom)) {
            Element managed = GovernanceFiles.child(context, "dependencyManagement");
            for (Element dependency : GovernanceFiles.children(GovernanceFiles.child(managed, "dependencies"), "dependency")) {
                if (GovernanceFiles.MODULES.contains(GovernanceFiles.text(dependency, "artifactId", ""))) {
                    validateInternalVersion(dependency, location + profileLabel(pom, context) + " [dependencyManagement]: ",
                            reactorVersion, false, violations);
                }
            }
        }
    }

    private static void validateInternalVersion(Element dependency, String location, String reactorVersion,
                                                boolean inheritedAllowed, List<String> violations) {
        String version = GovernanceFiles.text(dependency, "version", "");
        if ((inheritedAllowed && version.isEmpty()) || reactorVersion.equals(version)
                || version.equals("${project.version}") || version.equals("${pom.version}")) return;
        violations.add(location + "DEPENDENCY-VERSION " + GovernanceFiles.text(dependency, "artifactId", "")
                + " must use the reactor version " + reactorVersion + " or project.version; found " + version);
    }

    /** Every declared profile must preserve boundaries, even when inactive in this invocation. */
    private static List<Element> configurations(Element pom) {
        List<Element> contexts = new ArrayList<>();
        contexts.add(pom);
        contexts.addAll(GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile"));
        return contexts;
    }

    private static String profileLabel(Element pom, Element context) {
        return pom == context ? "" : " [profile " + GovernanceFiles.text(context, "id", "unnamed") + ']';
    }

    private static void validateBuild(Element build, String location, List<String> violations) {
        if (!"src/main/java".equals(GovernanceFiles.text(build, "sourceDirectory", "src/main/java"))
                || !"src/test/java".equals(GovernanceFiles.text(build, "testSourceDirectory", "src/test/java"))) {
            violations.add(location + "SOURCE-ROOTS keep standard module-local Java source roots");
        }
        for (Element resource : GovernanceFiles.children(GovernanceFiles.child(build, "resources"), "resource")) {
            String directory = GovernanceFiles.text(resource, "directory", "").replace('\\', '/');
            if (directory.contains("src/test") || directory.contains("..")) {
                violations.add(location + "TEST-RESOURCE-LEAK production resources include " + directory);
            }
        }
        List<Element> plugins = new ArrayList<>(GovernanceFiles.children(GovernanceFiles.child(build, "plugins"), "plugin"));
        plugins.addAll(GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.child(build, "pluginManagement"), "plugins"), "plugin"));
        for (Element plugin : plugins) {
            if (!"build-helper-maven-plugin".equals(GovernanceFiles.text(plugin, "artifactId", ""))) continue;
            for (Element execution : GovernanceFiles.children(GovernanceFiles.child(plugin, "executions"), "execution")) {
                for (Element goal : GovernanceFiles.children(GovernanceFiles.child(execution, "goals"), "goal")) {
                    if (Set.of("add-source", "add-test-source", "add-resource", "add-test-resource").contains(goal.getTextContent().strip())) {
                        violations.add(location + "SOURCE-ROOTS build-helper " + goal.getTextContent().strip()
                                + " would bypass the standard source/resource ownership inventory");
                    }
                }
            }
        }
    }

    private static List<Path> ownedSourcePaths(Path root) throws Exception {
        List<Path> paths = new ArrayList<>();
        for (String module : GovernanceFiles.MODULES) {
            for (String tree : List.of("main", "test")) {
                paths.addAll(GovernanceFiles.files(root.resolve(module).resolve("src/" + tree + "/java"), ".java"));
            }
        }
        return paths;
    }

    private static void validateSourceOwnership(Path root, List<String> violations) throws Exception {
        List<Path> paths = ownedSourcePaths(root);
        if (paths.isEmpty()) {
            validateServices(root, Map.of(), violations);
            return;
        }
        try (var context = JavaSourceContext.analyze(root, paths)) {
            Set<Path> annotated = TestNgSourceProjection.annotatedPaths(context);
            validatePackages(context, annotated, violations);
            Map<String, Source> sources = inventory(context, annotated, violations);
            for (Source source : sources.values()) validateSource(root, source, sources, violations);
            var applicationTests = applicationTestSources(context, annotated);
            violations.addAll(validateApplicationTestSubjects(root, sources, applicationTests));
            violations.addAll(validateApplicationValidationLayers(root, applicationTests));
            validateServices(root, sources, violations);
        }
    }

    private static Map<String, Source> inventory(JavaSourceContext context, Set<Path> annotated, List<String> violations) {
        Map<String, Source> sources = new LinkedHashMap<>();
        for (var selected : context.sources()) {
            Path file = selected.path();
            String location = selected.relativePath().toString().replace('\\', '/');
            String module = selected.relativePath().getName(0).toString();
            Path sourceRoot = context.root().resolve(module).resolve("src/main/java");
            if (!file.startsWith(sourceRoot)) {
                if (Set.of("atf-tests", "atf-governance").contains(module) && !annotated.contains(file))
                    violations.add(location + ": TESTS-HELPER move non-executable helpers to src/main/java");
                continue;
            }
            if (annotated.contains(file))
                violations.add(location + ": TESTS-ANNOTATION move annotated TestNG classes and fixtures to src/test/java");
            if (file.getFileName().toString().equals("package-info.java") || file.getFileName().toString().equals("module-info.java")) continue;
            String code = selected.facts().codeOnly();
            Matcher packageName = PACKAGE.matcher(code);
            if (!packageName.find()) {
                violations.add(location + ": PACKAGE missing named package");
                continue;
            }
            String namespace = packageName.group(1).replaceAll("\\s", "");
            String simpleName = file.getFileName().toString().replaceFirst("\\.java$", "");
            String name = namespace + '.' + simpleName;
            Path expected = Path.of(namespace.replace('.', '/')).resolve(file.getFileName());
            if (!sourceRoot.relativize(file).equals(expected)) {
                violations.add(location + ": PACKAGE-PATH expected " + expected);
            }
            Source previous = sources.putIfAbsent(name, new Source(module, file, namespace, code, selected.facts()));
            if (previous != null) violations.add(location + ": DUPLICATE-TYPE " + name + " also in " + previous.module);
            boolean productSupport = namespace.startsWith("com.ui.support") || namespace.startsWith("com.api.support");
            if (!Set.of("atf-tests", "atf-governance").contains(module) && ((productSupport && !(module.equals("atf-core") && COMPATIBILITY_SUPPORT.contains(name)))
                    || namespace.equals("com.atf") || namespace.startsWith("com.atf.")
                    || namespace.startsWith("com.ui.tests") || namespace.startsWith("com.api.tests"))) {
                violations.add(location + ": TEST-PRODUCT-LEAK move product helpers to atf-tests/src/main/java and annotated tests to src/test/java");
            }
        }
        return sources;
    }

    /** Package declarations and paths stay aligned in production, helpers and executable tests. */
    private static void validatePackages(JavaSourceContext context, Set<Path> annotated, List<String> violations) {
        for (var selected : context.sources()) {
            Path file = selected.path();
            String module = selected.relativePath().getName(0).toString();
            if (file.getFileName().toString().equals("module-info.java")) continue;
            Matcher declaration = PACKAGE.matcher(selected.facts().codeOnly());
            String location = GovernanceFiles.relative(context.root(), file) + ": ";
            if (!declaration.find()) {
                violations.add(location + "PACKAGE missing named package");
                continue;
            }
            String namespace = declaration.group(1).replaceAll("\\s", "");
            if (module.equals("atf-tests") && !namespace.matches("com\\.(?:api|ui)(?:\\..*)?"))
                violations.add(location + "TESTS-NAMESPACE application sources belong only to com.api or com.ui; move library checks to their owner");
            Path moduleRoot = context.root().resolve(module);
            Path testRoot = moduleRoot.resolve("src/test/java");
            boolean testSource = file.startsWith(testRoot);
            if (testSource && !module.equals("atf-tests")
                    && !verificationNamespace(module, namespace, file, annotated.contains(file)))
                violations.add(location + "VERIFICATION-NAMESPACE private checks and fixtures must use their library's owned package family");
            if (java.util.Arrays.stream(namespace.split("\\.")).anyMatch(part -> Set.of("ai", "core").contains(part)))
                violations.add(location + "PACKAGE-NAMING remove ai/core package segments; use the owned API, UI, reporting, support or verification namespace");
            Path expected = Path.of(namespace.replace('.', '/')).resolve(file.getFileName());
            Path sourceRoot = testSource ? testRoot : moduleRoot.resolve("src/main/java");
            if (!sourceRoot.relativize(file).equals(expected))
                violations.add(location + "PACKAGE-PATH expected " + expected);
        }
    }

    private static boolean verificationNamespace(String module, String namespace, Path file, boolean annotated) {
        switch (module) {
            case "atf-api": return inPackage(namespace, "com.api");
            case "atf-core": return (inPackage(namespace, "com.support") || inPackage(namespace, "com.reporting")
                    || inPackage(namespace, "com.ui")) && !inPackage(namespace, "com.ui.engine.selenium")
                    && !inPackage(namespace, "com.ui.engine.playwright");
            case "atf-playwright": return inPackage(namespace, "com.ui.engine.playwright");
            case "atf-selenium": return inPackage(namespace, "com.ui.engine.selenium");
            case "atf-reporting": return inPackage(namespace, "com.reporting")
                    || namespace.equals("com.ui.tests.reporting") && file.getFileName().toString().equals("UiReportSubject.java")
                    && !annotated;
            case "atf-governance": return inPackage(namespace, "com.atf.governance");
            default: return false;
        }
    }

    private static boolean inPackage(String namespace, String family) {
        return namespace.equals(family) || namespace.startsWith(family + '.');
    }

    private static List<JavaSourceContext.Source> applicationTestSources(JavaSourceContext context, Set<Path> annotated) {
        Path testRoot = context.root().resolve("atf-tests/src/test/java");
        return context.sources().stream()
                .filter(source -> source.path().startsWith(testRoot) && annotated.contains(source.path()))
                .toList();
    }

    /** A product-owned type is necessary evidence of application intent, not proof of assertion meaning. */
    private static List<String> validateApplicationTestSubjects(Path root, Map<String, Source> sources, List<JavaSourceContext.Source> applicationTests) {
        List<String> findings = new ArrayList<>();
        List<Map.Entry<String, Source>> subjects = sources.entrySet().stream()
                .filter(entry -> entry.getValue().module.equals("atf-tests")).collect(Collectors.toList());
        for (var selected : applicationTests) {
            Path file = selected.path();
            String code = selected.facts().codeOnly();
            Matcher namespace = PACKAGE.matcher(code);
            if (!namespace.find()) continue;
            String ownPackage = namespace.group(1).replaceAll("\\s", "");
            String body = IMPORT.matcher(code).replaceAll("");
            Set<String> usedTypes = JavaTypeReferences.simpleTypes(selected.facts().tree());
            boolean applicationSubject = false;
            for (Map.Entry<String, Source> subject : subjects) {
                String qualified = subject.getKey(), simple = qualified.substring(qualified.lastIndexOf('.') + 1);
                boolean imported = Pattern.compile("\\bimport\\s+" + Pattern.quote(qualified) + "\\s*;").matcher(code).find()
                        || Pattern.compile("\\bimport\\s+" + Pattern.quote(subject.getValue().namespace) + "\\.\\*\\s*;").matcher(code).find();
                boolean resolvedSimple = usedTypes.contains(simple) && !hasDifferentExplicitImport(code, simple, qualified)
                        && (ownPackage.equals(subject.getValue().namespace) || imported);
                boolean qualifiedUse = Pattern.compile("(?<![\\w$.])" + Pattern.quote(qualified) + "(?![\\w$])").matcher(body).find();
                if (resolvedSimple || qualifiedUse) { applicationSubject = true; break; }
            }
            if (!applicationSubject) findings.add(GovernanceFiles.relative(root, file)
                    + ": APPLICATION-TEST-SUBJECT no used application-owned main type; move framework-only contracts to Core, their adapter or governance");
        }
        return findings;
    }

    /** Scenarios call named product validations; low-level oracles remain in their owned helpers. */
    public static List<String> validateApplicationValidationLayers(Path root) throws Exception {
        List<Path> paths = ownedSourcePaths(root);
        if (paths.isEmpty()) return List.of();
        try (var context = JavaSourceContext.analyze(root, paths)) {
            return validateApplicationValidationLayers(root, applicationTestSources(context, TestNgSourceProjection.annotatedPaths(context)));
        }
    }

    private static List<String> validateApplicationValidationLayers(Path root, List<JavaSourceContext.Source> applicationTests) {
        List<String> findings = new ArrayList<>();
        List<String> assertionOwners = List.of("org.testng.Assert", "org.testng.asserts.Assertion",
                "org.testng.asserts.SoftAssert", "org.hamcrest.MatcherAssert",
                "com.api.validation.ResponseValidator", "com.api.validation.SchemaValidator");
        Pattern directOracle = Pattern.compile("\\b(?:(?:Assert|MatcherAssert)\\s*\\.\\s*(?:assert\\w*|expectThrows|fail)"
                + "|(?:ResponseValidator|SchemaValidator)\\s*\\.|assert\\s)");
        for (var test : applicationTests) {
            Path file = test.path();
            String code = test.facts().codeOnly();
            String owner = assertionOwners.stream().filter(type -> JavaSourceScanner.containsCodeNamespace(code, type))
                    .findFirst().orElse("");
            Matcher oracle = directOracle.matcher(code);
            if (!owner.isEmpty() || oracle.find()) {
                String observed = owner.isEmpty() ? oracle.group().strip() : owner;
                findings.add(GovernanceFiles.relative(root, file) + ": APPLICATION-VALIDATION-LAYER low-level assertion dependency="
                        + observed + " in an application scenario; delegate the same oracle to an owned validation helper");
            }
        }
        return findings;
    }

    private static void validateSource(Path root, Source source, Map<String, Source> sources, List<String> violations) {
        String location = GovernanceFiles.relative(root, source.file) + ": ";
        boolean productApi = source.namespace.equals("com.api.support") || source.namespace.startsWith("com.api.support.")
                || source.namespace.equals("com.api.tests") || source.namespace.startsWith("com.api.tests.");
        boolean apiNamespace = (source.namespace.equals("com.api") || source.namespace.startsWith("com.api.")) && !productApi;
        if (apiNamespace != source.module.equals("atf-api"))
            violations.add(location + "PACKAGE-OWNER reusable API source belongs to atf-api under com.api");
        boolean portableReview = source.namespace.equals("com.atf.governance.review")
                && Set.of("ProjectGovernance.java", "ProjectReviewInputs.java", "ProjectJavaRules.java", "ProjectDocumentationRules.java")
                .contains(source.file.getFileName().toString());
        boolean documentationOwner = source.namespace.equals("com.atf.governance.documentation")
                && Set.of("DocumentationEditionRules.java", "DocumentationGovernanceFixtures.java", "DocumentationPresentationRules.java",
                "DocumentationReadabilityRules.java", "DocumentationTechnologyRules.java", "DocumentationTranslationRules.java",
                "MarkdownDocumentationRules.java", "DiagramStyleRules.java",
                "DocumentationLinkDiagnostics.java", "LivingHtmlRules.java", "LivingPrincipleRules.java")
                .contains(source.file.getFileName().toString());
        boolean layoutOwner = source.namespace.equals("com.atf.governance.layout")
                && source.file.getFileName().toString().equals("DirectoryLayoutRules.java");
        boolean apiDocumentationOwner = source.namespace.equals("com.atf.governance.documentation.api")
                && source.file.getFileName().toString().equals("DocumentationApiSettingsRules.java");
        boolean diagramOwner = source.namespace.equals("com.atf.governance.documentation.diagram")
                && source.file.getFileName().toString().equals("DiagramLegendRules.java");
        boolean feedbackOwner = source.namespace.equals("com.atf.governance.documentation.feedback")
                && source.file.getFileName().toString().equals("FeedbackDocumentationRules.java");
        boolean rootDocumentationOwner = source.namespace.equals("com.atf.governance.documentation.root")
                && source.file.getFileName().toString().equals("RootReadmeRules.java");
        boolean executionDocumentationOwner = source.namespace.equals("com.atf.governance.documentation.execution")
                && source.file.getFileName().toString().equals("DocumentationExecutionRules.java");
        if (source.module.equals("atf-governance") && !source.namespace.equals("com.atf.governance")
                && !portableReview && !documentationOwner && !layoutOwner && !apiDocumentationOwner && !diagramOwner && !feedbackOwner && !rootDocumentationOwner && !executionDocumentationOwner)
            violations.add(location + "PACKAGE-OWNER source governance helpers belong under com.atf.governance");
        for (String engine : List.of("playwright", "selenium")) {
            String implementation = "com.ui.engine." + engine;
            String module = "atf-" + engine;
            if (source.namespace.equals(implementation) || source.namespace.startsWith(implementation + '.')) {
                if (!source.module.equals(module)) violations.add(location + "PACKAGE-OWNER " + implementation + " belongs to " + module);
            } else if (source.module.equals(module)) {
                violations.add(location + "PACKAGE-OWNER " + module + " owns only " + implementation + " implementations");
            }
        }
        if (source.module.equals("atf-reporting") && !source.namespace.equals("com.reporting")
                && !source.namespace.startsWith("com.reporting.")) {
            violations.add(location + "PACKAGE-OWNER reporting implementation belongs under com.reporting");
        }
        for (String sdk : SDKS) {
            boolean allowed = source.module.equals("atf-playwright") && sdk.equals("com.microsoft.playwright")
                    || source.module.equals("atf-selenium") && sdk.equals("org.openqa.selenium")
                    || source.module.equals("atf-reporting") && sdk.startsWith("com.aventstack")
                    || source.module.equals("atf-api") && sdk.equals("io.restassured")
                    || source.module.equals("atf-tests") && sdk.equals("io.restassured");
            if (!allowed && JavaSourceScanner.containsCodeNamespace(source.code, sdk)) {
                violations.add(location + "SDK-OWNERSHIP " + sdk + " is outside " + source.module);
            }
        }
        if (!source.module.equals("atf-governance") && JavaSourceScanner.containsCodeNamespace(source.code, "atf.governance"))
            violations.add(location + "SDK-OWNERSHIP common governance imports belong only to atf-governance");
        for (String retired : List.of("com.mcp", "com.agent", "com.agents", "com.generation")) {
            if (JavaSourceScanner.containsCodeNamespace(source.code, retired)) violations.add(location + "RETIRED-GENERATION " + retired);
        }
        Matcher imports = IMPORT.matcher(source.code);
        Set<String> declarations = new HashSet<>();
        while (imports.find()) {
            if (!declarations.add(imports.group().replaceAll("\\s", ""))) {
                violations.add(location + "DUPLICATE-IMPORT " + imports.group().strip());
            }
            String name = imports.group(1).replaceAll("\\s", "");
            if (name.endsWith(".*")) {
                violations.add(location + "IMPORT-WILDCARD name each imported type or static member explicitly");
                String prefix = name.substring(0, name.length() - 2);
                for (Source owner : sources.values()) {
                    if (owner.namespace.equals(prefix) && !mayReference(source.module, owner.module)) {
                        violations.add(location + "IMPORT-OWNERSHIP " + name + " includes " + owner.module);
                        break;
                    }
                }
            }
        }
        Matcher references = QUALIFIED.matcher(source.code);
        while (references.find()) {
            String name = references.group().replaceAll("\\s", "");
            Source owner = sources.get(name);
            while (owner == null && name.contains(".")) {
                name = name.substring(0, name.lastIndexOf('.'));
                owner = sources.get(name);
            }
            if (owner != null && !mayReference(source.module, owner.module)) {
                violations.add(location + "IMPORT-OWNERSHIP " + name + " belongs to " + owner.module);
            }
        }
        List<Map.Entry<String, Source>> samePackage = sources.entrySet().stream()
                .filter(entry -> entry.getValue().namespace.equals(source.namespace))
                .filter(entry -> !mayReference(source.module, entry.getValue().module)).collect(Collectors.toList());
        if (!samePackage.isEmpty()) {
            {
                Set<String> simpleTypes = JavaTypeReferences.simpleTypes(source.facts.tree());
                for (Map.Entry<String, Source> entry : samePackage) {
                    String name = entry.getKey();
                    String simple = name.substring(name.lastIndexOf('.') + 1);
                    if (simpleTypes.contains(simple) && !hasDifferentExplicitImport(source.code, simple, name)) {
                        violations.add(location + "SIMPLE-TYPE-OWNERSHIP " + simple + " in package " + source.namespace
                                + " belongs to " + entry.getValue().module);
                    }
                }
            }
        }
    }

    private static void validateReportingScope(Element pom, String location, List<String> findings) {
        var dependencies = pom.getElementsByTagName("dependency");
        for (int index = 0; index < dependencies.getLength(); index++) {
            Element dependency = (Element) dependencies.item(index);
            String group = GovernanceFiles.text(dependency, "groupId", "");
            if (group.startsWith("io.qameta.allure")) findings.add(location
                    + ": RETIRED-REPORTING Extent is the maintained backend; remove the retired dependency "
                    + group + ':' + GovernanceFiles.text(dependency, "artifactId", ""));
        }
    }

    private static boolean hasDifferentExplicitImport(String code, String simpleName, String owner) {
        Matcher imports = Pattern.compile("\\bimport\\s+(?!static\\s)([\\w$]+(?:\\s*\\.\\s*[\\w$]+)+)\\s*;").matcher(code);
        while (imports.find()) {
            String imported = imports.group(1).replaceAll("\\s", "");
            if (imported.endsWith('.' + simpleName) && !imported.equals(owner)) return true;
        }
        return false;
    }

    private static boolean mayReference(String module, String owner) {
        return module.equals(owner) || module.equals("atf-tests") && Set.of("atf-core", "atf-api").contains(owner)
                || !module.equals("atf-core") && !module.equals("atf-governance") && owner.equals("atf-core");
    }

    private static void validateServices(Path root, Map<String, Source> sources, List<String> violations) throws Exception {
        Map<String, String> services = Map.of("atf-playwright", UI_SPI, "atf-selenium", UI_SPI, "atf-reporting", REPORTING_SPI);
        for (Map.Entry<String, String> entry : services.entrySet()) {
            Path descriptor = root.resolve(entry.getKey()).resolve("src/main/resources/META-INF/services").resolve(entry.getValue());
            if (!Files.isRegularFile(descriptor)) {
                violations.add(GovernanceFiles.relative(root, descriptor) + ": SERVICE missing provider descriptor");
                continue;
            }
            List<String> providers = Files.readAllLines(descriptor).stream().map(line -> line.split("#", 2)[0].strip())
                    .filter(line -> !line.isEmpty()).collect(Collectors.toList());
            if (providers.size() != 1) violations.add(GovernanceFiles.relative(root, descriptor) + ": SERVICE expected exactly one provider, found " + providers);
            for (String provider : providers) {
                Source owner = sources.get(provider);
                if (owner == null || !owner.module.equals(entry.getKey())) {
                    violations.add(GovernanceFiles.relative(root, descriptor) + ": SERVICE-OWNER provider " + provider + " must be defined by " + entry.getKey());
                }
            }
        }
        for (String spi : List.of(UI_SPI, REPORTING_SPI)) {
            if (!sources.containsKey(spi) || !sources.get(spi).module.equals("atf-core")) {
                violations.add("atf-core: SPI-OWNER " + spi + " must be a Core contract");
            }
            Path descriptor = root.resolve("atf-core/src/main/resources/META-INF/services").resolve(spi);
            if (Files.exists(descriptor)) violations.add("atf-core: SERVICE Core must not register an adapter provider: " + spi);
        }
    }

    /** Scoped action-contract style: real per-invocation release, with resource mechanics outside test bodies. */
    static List<String> actionLifecycleProblems(String source) {
        List<String> problems = new ArrayList<>();
        boolean before = false, after = false;
        var facts = JavaSourceFacts.parse(source);
        var methods = TestNgSourceProjection.lifecycleMethods(facts).stream()
                .collect(Collectors.toMap(MethodDeclaration::identity, method -> method));
        for (Tree declaration : facts.tree().getTypeDecls()) {
            if (!(declaration instanceof ClassTree type)) continue;
            String owner = facts.packageName().isEmpty() ? type.getSimpleName().toString() : facts.packageName() + '.' + type.getSimpleName();
            for (Tree member : type.getMembers()) {
                if (!(member instanceof MethodTree method) || method.getReturnType() == null) continue;
                String parameters = method.getParameters().stream().map(parameter -> parameter.getType().toString()).collect(Collectors.joining(","));
                var projected = methods.get(owner + '#' + method.getName() + '(' + parameters + ')');
                if (projected == null) continue;
                if (alwaysRun(projected, TestNgSourceProjection.BEFORE_METHOD)) before = true;
                if (alwaysRun(projected, TestNgSourceProjection.AFTER_METHOD)) {
                    boolean[] releases = {false};
                    new TreeScanner<Void, Void>() {
                        @Override public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
                            if (call.getMethodSelect() instanceof MemberSelectTree
                                    && ((MemberSelectTree) call.getMethodSelect()).getIdentifier().contentEquals("close")) releases[0] = true;
                            return super.visitMethodInvocation(call, unused);
                        }
                    }.scan(method.getBody(), null);
                    after |= releases[0];
                }
                boolean test = projected.annotations().stream().anyMatch(TestNgSourceProjection::testNg);
                if (test) new TreeScanner<Void, Void>() {
                    @Override public Void visitTry(TryTree block, Void unused) {
                        if (block.getFinallyBlock() != null) problems.add("TEST-LIFECYCLE-READABILITY "
                                + method.getName() + " duplicates fixture cleanup inside the test body");
                        return super.visitTry(block, unused);
                    }
                }.scan(method.getBody(), null);
            }
        }
        if (!before || !after) problems.add("TEST-INVOCATION-CLEANUP require alwaysRun BeforeMethod and an AfterMethod that actually closes its fixture");
        return problems;
    }

    private static boolean alwaysRun(MethodDeclaration method, String hook) {
        return method.annotations().stream().filter(annotation -> annotation.matches(hook))
                .flatMap(annotation -> annotation.arguments().stream())
                .anyMatch(argument -> argument instanceof AssignmentTree assignment
                        && assignment.getVariable().toString().equals("alwaysRun")
                        && unwrap(assignment.getExpression()) instanceof LiteralTree literal
                        && Boolean.TRUE.equals(literal.getValue()));
    }

    private static Tree unwrap(Tree tree) {
        while (tree instanceof ParenthesizedTree) tree = ((ParenthesizedTree) tree).getExpression();
        return tree;
    }

    private static final class Source {
        final String module;
        final Path file;
        final String namespace;
        final String code;
        final atf.governance.jvm.JavaSourceFacts facts;

        Source(String module, Path file, String namespace, String code, atf.governance.jvm.JavaSourceFacts facts) {
            this.module = module;
            this.file = file;
            this.namespace = namespace;
            this.code = code;
            this.facts = facts;
        }
    }
}
