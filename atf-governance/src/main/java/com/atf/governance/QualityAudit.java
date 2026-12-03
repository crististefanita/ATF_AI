package com.atf.governance;

import org.w3c.dom.Element;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Explicit maintenance entry point; no application runtime dependency or E2E selection. */
public final class QualityAudit {
    private static final long PHASE_TIMEOUT_SECONDS = TimeUnit.MINUTES.toSeconds(30);
    private static final Map<String, String> REPORTS = Map.of("spotbugs", "spotbugsXml.xml", "pmd", "pmd.xml",
            "cpd", "cpd.xml", "checkstyle", "checkstyle-result.xml");
    private QualityAudit() { }

    public static void main(String[] args) {
        int exit = 2;
        try {
            if (args.length == 1 && "--help".equals(args[0])) {
                System.out.println("QualityAudit --output <new-external-directory> [--root <reactor>] [--maven-home <installation>] [--maven-repo <cache>], or --config <UTF-8-properties-file>");
                return;
            }
            exit = run(options(args), QualityAudit::maven);
        } catch (Exception failure) {
            System.err.println("QUALITY-INCOMPLETE: " + failure.getMessage()
                    + " Repair hint: Inspect the preserved phase log and run.json; correct the source, installation or native output, then use a new evidence directory. Owner: docs/quality/Static_Analysis.md.");
        }
        System.exit(exit);
    }

    static Map<String, String> options(String[] args) throws Exception {
        if (args.length == 2 && "--config".equals(args[0])) {
            java.util.Properties values = new UniqueProperties();
            try (java.io.Reader reader = Files.newBufferedReader(Path.of(args[1]), StandardCharsets.UTF_8)) {
                values.load(reader);
            }
            List<String> expanded = new ArrayList<>();
            for (String key : values.stringPropertyNames().stream().sorted().collect(Collectors.toList())) {
                expanded.add("--" + key);
                expanded.add(values.getProperty(key));
            }
            args = expanded.toArray(new String[0]);
        }
        Map<String, String> options = new LinkedHashMap<>();
        Set<String> allowed = Set.of("--root", "--output", "--maven-home", "--maven-repo");
        QualityAuditInputs.require(args.length % 2 == 0, "QUALITY-ARGUMENT", "Use named option/value pairs; see --help.");
        for (int index = 0; index < args.length; index += 2) {
            QualityAuditInputs.require(allowed.contains(args[index]) && !args[index + 1].isBlank()
                    && options.putIfAbsent(args[index], args[index + 1]) == null,
                    "QUALITY-ARGUMENT", "Use each supported option exactly once; arbitrary Maven flags are not accepted.");
        }
        QualityAuditInputs.require(options.containsKey("--output"), "QUALITY-OUTPUT", "Supply a unique external --output directory.");
        return options;
    }

    private static final class UniqueProperties extends java.util.Properties {
        private static final long serialVersionUID = 1L;

        @Override
        public synchronized Object put(Object key, Object value) {
            if (containsKey(key)) {
                throw new IllegalArgumentException("QUALITY-ARGUMENT: Repair hint: Keep each UTF-8 configuration key unique. Owner: docs/quality/Static_Analysis.md.");
            }
            return super.put(key, value);
        }
    }

    @FunctionalInterface
    interface Executor {
        int execute(Path root, Path phase, Path home, Path repository, List<String> goals) throws Exception;
    }

    static int run(Map<String, String> options, Executor executor) throws Exception {
        Path root = Path.of(options.getOrDefault("--root", ".")).toRealPath();
        Files.createDirectories(root.resolve("target"));
        try (FileChannel channel = FileChannel.open(root.resolve("target/quality-audit.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = acquire(channel)) {
            Path output = QualityAuditInputs.reserveOutput(root, Path.of(options.get("--output")));
            Map<String, Object> run = QualityAuditInputs.row("schemaVersion", 1, "role", "CODE_QUALITY_AUDIT", "status", "RUNNING",
                    "started", Instant.now().toString(), "javaVersion", System.getProperty("java.runtime.version"),
                    "mode", "Advisory findings; native governance failures and incomplete producers have nonzero exits.");
            List<Map<String, Object>> phases = new ArrayList<>();
            run.put("phases", phases);
            QualityAuditInputs.write(output.resolve("run.json"), run);
            try {
                List<String> configuration = StaticAnalysisRules.validate(root);
                QualityAuditInputs.require(configuration.isEmpty(), "QUALITY-CONFIGURATION", String.join("; ", configuration));
                Path home = Path.of(options.getOrDefault("--maven-home", System.getenv().getOrDefault("MAVEN_HOME", ""))).toAbsolutePath().normalize();
                Path repository = Path.of(options.getOrDefault("--maven-repo", Path.of(System.getProperty("user.home"), ".m2/repository").toString())).toAbsolutePath().normalize();
                QualityAuditInputs.require(Files.isRegularFile(home.resolve("bin/m2.conf")), "QUALITY-MAVEN", "Set MAVEN_HOME or --maven-home to the Maven installation.");
                QualityAuditInputs source = QualityAuditInputs.capture(root, output);
                run.put("sourceCommit", source.commit);
                Set<String> expected = expectedTests(root);
                for (String phaseName : List.of("governance", "spotbugs", "pmd", "checkstyle")) {
                    Path phase = output.resolve(phaseName);
                    Files.createDirectory(phase);
                    List<String> tools = "pmd".equals(phaseName) ? List.of("pmd", "cpd") : List.of(phaseName);
                    archivePrevious(root, source.modules, tools, phase);
                    List<String> goals = goals(phaseName);
                    Map<String, Object> phaseRecord = QualityAuditInputs.row("phase", phaseName, "goals", goals, "started", Instant.now().toString(), "status", "RUNNING");
                    phases.add(phaseRecord);
                    QualityAuditInputs.write(output.resolve("run.json"), run);
                    int code = executor.execute(root, phase, home, repository, goals);
                    phaseRecord.put("exitCode", code);
                    phaseRecord.put("ended", Instant.now().toString());
                    source.assertUnchanged();
                    List<Map<String, Object>> reports = new ArrayList<>();
                    phaseRecord.put("reports", reports);
                    if ("governance".equals(phaseName)) {
                        Path nativeFile = copy(root.resolve("atf-governance/target/surefire-reports/TEST-TestSuite.xml"), phase.resolve("native/TEST-TestSuite.xml"));
                        Map<String, Object> result = QualityAuditReports.governance(nativeFile, expected);
                        reports.add(QualityAuditInputs.row("path", relative(output, nativeFile), "sha256", QualityAuditInputs.sha(Files.readAllBytes(nativeFile)), "result", result));
                        if (!"PASSED".equals(result.get("status"))) {
                            phaseRecord.put("status", "GOVERNANCE_FAILED");
                            run.put("status", "GOVERNANCE_FAILED");
                            run.put("ended", Instant.now().toString());
                            QualityAuditInputs.write(output.resolve("run.json"), run);
                            return 1;
                        }
                    } else {
                        for (String module : source.modules) {
                            for (String tool : tools) {
                                Path nativeFile = copy(root.resolve(module + "/target/" + REPORTS.get(tool)), phase.resolve("native/" + module + '/' + REPORTS.get(tool)));
                                Map<String, Object> report = QualityAuditReports.analyzer(tool, module, nativeFile, source);
                                report.put("path", relative(output, nativeFile));
                                report.put("sha256", QualityAuditInputs.sha(Files.readAllBytes(nativeFile)));
                                reports.add(report);
                            }
                            copyReaders(root.resolve(module + "/target/reports"), phase.resolve("readers/" + module));
                        }
                    }
                    QualityAuditInputs.require(code == 0, "QUALITY-PRODUCER", "Resolve the nonzero Maven exit in " + phaseName + "/maven.log. Unicode child-launch failures on Windows require a separate ASCII checkout qualification, not a passing receipt.");
                    phaseRecord.put("status", "governance".equals(phaseName) ? "PASSED" : "ANALYZED");
                    QualityAuditInputs.write(output.resolve("run.json"), run);
                }
                source.assertUnchanged();
                captureArtifacts(root, repository, phases, output);
                run.put("status", "COMPLETE");
                run.put("ended", Instant.now().toString());
                QualityAuditInputs.write(output.resolve("run.json"), run);
                return 0;
            } catch (Exception failure) {
                if (!phases.isEmpty() && "RUNNING".equals(phases.get(phases.size() - 1).get("status"))) {
                    phases.get(phases.size() - 1).put("status", "INCOMPLETE");
                }
                run.put("status", "INCOMPLETE");
                run.put("failure", failure.getMessage());
                run.put("ended", Instant.now().toString());
                QualityAuditInputs.write(output.resolve("run.json"), run);
                throw failure;
            }
        }
    }

    static FileLock acquire(FileChannel channel) throws Exception {
        FileLock lock = null;
        try {
            lock = channel.tryLock();
        } catch (OverlappingFileLockException busy) {
            // A second cooperating runner must not modify the same Maven outputs.
        }
        QualityAuditInputs.require(lock != null, "QUALITY-LOCK", "Wait for the other audit in this checkout; use an independent snapshot for parallel work.");
        return lock;
    }

    static List<String> goals(String phase) {
        if ("governance".equals(phase)) {
            return List.of("-Dtest=" + String.join(",", QualityAuditReports.GOVERNANCE_CLASSES), "-Dsurefire.failIfNoSpecifiedTests=false", "verify");
        }
        List<String> result = new ArrayList<>(List.of("-Pquality-audit", "-DskipTests", "package"));
        result.addAll("pmd".equals(phase) ? List.of("pmd:pmd", "pmd:cpd") : List.of(phase + ':' + phase));
        return result;
    }

    static Set<String> expectedTests(Path root) throws Exception {
        Set<String> expected = Files.readAllLines(root.resolve(TestMethodInventoryRules.INVENTORY), StandardCharsets.UTF_8).stream()
                .filter(line -> QualityAuditReports.GOVERNANCE_CLASSES.stream().anyMatch(type -> line.startsWith(type + '#')))
                .peek(line -> {
                    if (!line.endsWith("()")) {
                        throw new IllegalArgumentException("QUALITY-NATIVE-TESTS: Keep the audit component selection parameter-free and pinned.");
                    }
                }).map(line -> line.substring(0, line.length() - 2)).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        QualityAuditInputs.require(QualityAuditReports.GOVERNANCE_CLASSES.stream().allMatch(type -> expected.stream().anyMatch(key -> key.startsWith(type + '#'))),
                "QUALITY-NATIVE-TESTS", "Pin every audit governance class and method before execution.");
        return expected;
    }

    private static void archivePrevious(Path root, List<String> modules, List<String> tools, Path phase) throws Exception {
        for (String module : modules) {
            List<Path> previous = new ArrayList<>();
            if (tools.contains("governance")) {
                Path directory = root.resolve(module + "/target/surefire-reports");
                if (Files.isDirectory(directory)) {
                    try (Stream<Path> files = Files.list(directory)) {
                        previous.addAll(files.filter(file -> file.getFileName().toString().matches("TEST-.*\\.xml")).collect(Collectors.toList()));
                    }
                }
            } else {
                for (String tool : tools) {
                    previous.add(root.resolve(module + "/target/" + REPORTS.get(tool)));
                }
            }
            for (Path file : previous) {
                if (Files.exists(file)) {
                    Path destination = phase.resolve("preexisting/" + module + '/' + file.getFileName());
                    Files.createDirectories(destination.getParent());
                    Files.move(file, destination);
                }
            }
        }
    }

    private static Path copy(Path source, Path destination) throws Exception {
        QualityAuditInputs.require(Files.isRegularFile(source) && !Files.isSymbolicLink(source), "QUALITY-REPORT", "Restore the freshly produced native report: " + source);
        Files.createDirectories(destination.getParent());
        Files.copy(source, destination);
        return destination;
    }

    private static void copyReaders(Path source, Path destination) throws Exception {
        if (Files.isDirectory(source)) {
            try (Stream<Path> files = Files.walk(source)) {
                for (Path file : files.filter(Files::isRegularFile).collect(Collectors.toList())) {
                    QualityAuditInputs.require(!Files.isSymbolicLink(file) && file.toRealPath().startsWith(source.toRealPath()), "QUALITY-REPORT", "Keep original readers inside their producer directory.");
                    copy(file, destination.resolve(source.relativize(file)));
                }
            }
        }
    }

    static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    static String argument(String value) throws Exception {
        QualityAuditInputs.require(!value.contains("\n") && !value.contains("\r"), "QUALITY-ARGUMENT", "Use filesystem paths without line breaks.");
        return '"' + value.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    static Map<String, String> runnerClasses(Path root) throws Exception {
        Path classes = root.resolve("atf-governance/target/classes").toRealPath();
        Path loaded = Path.of(QualityAudit.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath();
        QualityAuditInputs.require(classes.equals(loaded), "QUALITY-RUNNER", "Launch the runner from this checkout's freshly built atf-governance/target/classes.");
        Map<String, String> result = new LinkedHashMap<>();
        for (String name : List.of("QualityAudit", "QualityAudit$Executor", "QualityAudit$UniqueProperties", "QualityAuditInputs", "QualityAuditReports", "QualityAuditMaven", "StaticAnalysisRules")) {
            String relative = "com/atf/governance/" + name + ".class";
            result.put(relative, QualityAuditInputs.sha(Files.readAllBytes(classes.resolve(relative))));
        }
        result.putAll(libraryBindings(root));
        return result;
    }

    /** The actual CLI binds loaded report/XML algorithms to the frozen checkout's physical publications. */
    static Map<String, String> libraryBindings(Path root) throws Exception {
        try {
            Element module = GovernanceFiles.pom(root.resolve("atf-governance/pom.xml"));
            String version = dependencyVersion(root, module, "atf-governance-kit");
            var result = new LinkedHashMap<String, String>();
            verifyLibrary(root, "atf-governance-kit", version, result, atf.governance.reports.NativeAnalyzerReports.class,
                    atf.governance.reports.NativeTestReports.class, atf.governance.reports.NativeXmlReports.class,
                    atf.governance.xml.XmlDocuments.class);
            Element kit = GovernanceFiles.pom(root.resolve("lib/atf-governance-kit-" + version + ".pom"));
            String coreVersion = dependencyVersion(root, kit, "atf-core");
            verifyLibrary(root, "atf-core", coreVersion, result, atf.core.files.AtfJavaSourceReferences.class);
            return java.util.Collections.unmodifiableMap(result);
        } catch (Exception invalid) {
            throw new java.io.IOException("QUALITY-RUNNER-DRIFT: Repair hint: Bootstrap the pinned binary pairs and launch the audit with those exact archives; retain the failed evidence. Owner: docs/quality/Static_Analysis.md.", invalid);
        }
    }

    private static String dependencyVersion(Path root, Element pom, String artifact) throws Exception {
        var declarations = GovernanceFiles.children(GovernanceFiles.child(pom, "dependencies"), "dependency").stream()
                .filter(item -> "atf.api".equals(GovernanceFiles.text(item, "groupId", ""))
                        && artifact.equals(GovernanceFiles.text(item, "artifactId", ""))).toList();
        if (declarations.size() != 1) throw new IllegalArgumentException("One declared pinned library dependency required");
        String version = GovernanceFiles.text(declarations.get(0), "version", "");
        if (version.isBlank()) {
            Element parent = GovernanceFiles.pom(root.resolve("pom.xml"));
            var managed = GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.child(parent, "dependencyManagement"), "dependencies"), "dependency").stream()
                    .filter(item -> "atf.api".equals(GovernanceFiles.text(item, "groupId", ""))
                            && artifact.equals(GovernanceFiles.text(item, "artifactId", ""))).toList();
            if (managed.size() != 1) throw new IllegalArgumentException("One managed pinned library version required");
            version = GovernanceFiles.text(managed.get(0), "version", "");
        }
        if (version.startsWith("\u0024{")) version = GovernanceFiles.text(GovernanceFiles.child(GovernanceFiles.pom(root.resolve("pom.xml")), "properties"),
                version.substring(2, version.length() - 1), "");
        if (!version.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Literal pinned library version required");
        return version;
    }

    private static void verifyLibrary(Path root, String artifact, String version, Map<String, String> bindings, Class<?>... anchors) throws Exception {
        String jar = "lib/" + artifact + '-' + version + ".jar", pom = "lib/" + artifact + '-' + version + ".pom";
        String jarHash = atf.governance.evidence.CanonicalFiles.digest(root.resolve(jar));
        String pomHash = atf.governance.evidence.CanonicalFiles.digest(root.resolve(pom));
        var pair = new atf.governance.publication.PublishedLibrary.Pair("atf.api:" + artifact + ':' + version, jar, pom, jarHash, pomHash);
        for (Class<?> anchor : anchors) atf.governance.publication.PublishedLibrary.verifyPair(root, pair,
                atf.governance.LibraryIdentity.loaded(anchor));
        bindings.put(jar, jarHash);
        bindings.put(pom, pomHash);
    }

    private static int maven(Path root, Path phase, Path home, Path repository, List<String> goals) throws Exception {
        Map<String, String> bootstrap = runnerClasses(root);
        List<Path> boot;
        try (Stream<Path> files = Files.list(home.resolve("boot"))) {
            boot = files.filter(file -> file.getFileName().toString().matches("plexus-classworlds-[0-9.]+\\.jar")).collect(Collectors.toList());
        }
        QualityAuditInputs.require(boot.size() == 1, "QUALITY-MAVEN", "Use one complete Maven installation with its Classworlds boot JAR.");
        Files.createDirectories(root.resolve("target/quality-audit-temp"));
        List<String> arguments = new ArrayList<>(List.of("-B", "-ntp", "--show-version", "-f", root.resolve("pom.xml").toString(), "-Dmaven.repo.local=" + repository));
        arguments.addAll(goals);
        java.util.Properties values = new java.util.Properties();
        values.setProperty("maven.home", home.toString());
        values.setProperty("classworlds.conf", home.resolve("bin/m2.conf").toString());
        values.setProperty("maven.multiModuleProjectDirectory", root.toString());
        values.setProperty("java.io.tmpdir", root.resolve("target/quality-audit-temp").toString());
        values.setProperty("boot.jar", boot.get(0).toString());
        values.setProperty("argument.count", Integer.toString(arguments.size()));
        for (int index = 0; index < arguments.size(); index++) {
            values.setProperty("argument." + index, arguments.get(index));
        }
        Path properties = phase.resolve("maven.properties");
        try (java.io.Writer writer = Files.newBufferedWriter(properties, StandardCharsets.UTF_8)) {
            values.store(writer, "Owned Maven inputs; read explicitly as UTF-8");
        }
        Path bootstrapClass = phase.resolve("bootstrap/com/atf/governance/QualityAuditMaven.class");
        Files.createDirectories(bootstrapClass.getParent());
        try (java.io.InputStream bytes = QualityAuditMaven.class.getResourceAsStream("QualityAuditMaven.class")) {
            QualityAuditInputs.require(bytes != null, "QUALITY-RUNNER", "Build the owned Maven bootstrap class before execution.");
            Files.copy(bytes, bootstrapClass);
        }
        List<String> vmArguments = List.of("-Xmx512m", "-XX:ActiveProcessorCount=2", "-Dfile.encoding=UTF-8", "-cp", "bootstrap", "com.atf.governance.QualityAuditMaven", "maven.properties");
        List<String> encoded = new ArrayList<>();
        for (String item : vmArguments) {
            encoded.add(argument(item));
        }
        Path file = phase.resolve("arguments.txt");
        Files.writeString(file, String.join("\n", encoded) + '\n', StandardCharsets.UTF_8);
        Path java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java");
        QualityAuditInputs.write(phase.resolve("invocation.json"), QualityAuditInputs.row("java", java.toString(), "arguments", arguments,
                "argumentFileSha256", QualityAuditInputs.sha(Files.readAllBytes(file)), "mavenBootJarSha256", QualityAuditInputs.sha(Files.readAllBytes(boot.get(0))),
                "bootstrapClasses", bootstrap, "propertiesSha256", QualityAuditInputs.sha(Files.readAllBytes(properties)), "vmArguments", vmArguments,
                "workingDirectory", phase.toString(), "timeoutSeconds", PHASE_TIMEOUT_SECONDS));
        ProcessBuilder builder = new ProcessBuilder(java.toString(), "@arguments.txt").directory(phase.toFile()).redirectErrorStream(true).redirectOutput(phase.resolve("maven.log").toFile());
        for (String name : List.of("JDK_JAVA_OPTIONS", "_JAVA_OPTIONS", "MAVEN_OPTS")) {
            builder.environment().remove(name);
        }
        builder.environment().put("JAVA_TOOL_OPTIONS", "-Xmx512m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8");
        builder.environment().put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
        Process process = builder.start();
        try {
            QualityAuditInputs.require(process.waitFor(PHASE_TIMEOUT_SECONDS, TimeUnit.SECONDS), "QUALITY-TIMEOUT", "Inspect the bounded producer log and use a new evidence directory after resolving the stalled phase.");
            QualityAuditInputs.require(bootstrap.equals(runnerClasses(root)), "QUALITY-RUNNER-DRIFT", "Rebuild the runner from the frozen source, then restart into a new evidence directory.");
            return process.exitValue();
        } finally {
            if (process.isAlive()) {
                try (Stream<ProcessHandle> children = process.descendants()) {
                    children.forEach(ProcessHandle::destroyForcibly);
                }
                process.destroyForcibly();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void captureArtifacts(Path root, Path repository, List<Map<String, Object>> phases, Path output) throws Exception {
        List<Map<String, Object>> artifacts = new ArrayList<>();
        Element pom = GovernanceFiles.pom(root.resolve("pom.xml"));
        Element profile = GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile").stream().filter(item -> "quality-audit".equals(GovernanceFiles.text(item, "id", ""))).findFirst().orElseThrow();
        for (Element plugin : GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.child(profile, "build"), "plugins"), "plugin")) {
            artifact(repository, artifacts, GovernanceFiles.text(plugin, "groupId", ""), GovernanceFiles.text(plugin, "artifactId", ""), GovernanceFiles.text(plugin, "version", ""));
        }
        Element governance = GovernanceFiles.pom(root.resolve("atf-governance/pom.xml"));
        Element archunit = GovernanceFiles.children(GovernanceFiles.child(governance, "dependencies"), "dependency").stream()
                .filter(item -> "archunit".equals(GovernanceFiles.text(item, "artifactId", ""))).findFirst().orElseThrow();
        artifact(repository, artifacts, "com.tngtech.archunit", "archunit", GovernanceFiles.text(archunit, "version", ""));
        for (Map<String, Object> phase : phases) {
            List<Map<String, Object>> reports = (List<Map<String, Object>>) phase.get("reports");
            if ("pmd".equals(phase.get("phase"))) {
                QualityAuditInputs.require(reports.stream().map(report -> report.get("engineVersion")).distinct().count() == 1,
                        "QUALITY-ENGINE", "Keep PMD and CPD on the same resolved engine version.");
            }
            for (String tool : REPORTS.keySet()) {
                Set<String> versions = reports.stream().filter(report -> tool.equals(report.get("tool"))).map(report -> (String) report.get("engineVersion")).collect(Collectors.toSet());
                if (!versions.isEmpty()) {
                    QualityAuditInputs.require(versions.size() == 1, "QUALITY-ENGINE", "Use one resolved engine version across all reactor modules.");
                    String version = versions.iterator().next();
                    if ("spotbugs".equals(tool)) {
                        artifact(repository, artifacts, "com.github.spotbugs", "spotbugs", version);
                    } else if ("checkstyle".equals(tool)) {
                        artifact(repository, artifacts, "com.puppycrawl.tools", "checkstyle", version);
                    } else if ("pmd".equals(tool)) {
                        artifact(repository, artifacts, "net.sourceforge.pmd", "pmd-java", version);
                        artifact(repository, artifacts, "net.sourceforge.pmd", "pmd-core", version);
                    }
                }
            }
        }
        QualityAuditInputs.write(output.resolve("toolchain.json"), QualityAuditInputs.row("repository", repository.toString(), "artifacts", artifacts,
                "scope", "Resolved analyzer/plugin JAR hashes; this is not a complete transitive SBOM."));
    }

    private static void artifact(Path repository, List<Map<String, Object>> artifacts, String group, String name, String version) throws Exception {
        String relative = group.replace('.', '/') + '/' + name + '/' + version + '/' + name + '-' + version + ".jar";
        Path file = repository.resolve(relative);
        QualityAuditInputs.require(Files.isRegularFile(file), "QUALITY-ARTIFACT", "Retain the resolved analyzer/plugin artifact in the selected Maven repository: " + relative);
        artifacts.add(QualityAuditInputs.row("path", relative, "sha256", QualityAuditInputs.sha(Files.readAllBytes(file))));
    }
}
