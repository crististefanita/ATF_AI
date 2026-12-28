package com.atf.governance;

import atf.governance.evidence.CanonicalFiles;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Synthetic native inputs exercise audit components; they are not tool or product executions. */
public class QualityAuditGovernanceTest {
    private Fixture fixture;

    @BeforeMethod(alwaysRun = true)
    public void prepareOwnedInputs() throws Exception {
        fixture = new Fixture();
    }

    @AfterMethod(alwaysRun = true)
    public void removeOwnedInputs() throws Exception {
        Fixture owned = fixture;
        fixture = null;
        if (owned != null) {
            owned.close();
        }
    }

    @Test
    public void analyzerObservationsRemainAdvisoryAndCarryFrozenSourceIdentity() throws Exception {
        Map<String, Object> result = fixture.report("pmd", "<file name=\"" + fixture.main() + "\"><violation rule=\"Example\" beginline=\"1\">Review the contract</violation></file>");
        Assert.assertEquals(result.get("observations"), 1);
        Map<?, ?> finding = (Map<?, ?>) ((List<?>) result.get("findings")).get(0);
        Assert.assertEquals(finding.get("sourceSet"), "main");
        Assert.assertEquals(finding.get("sourceSha256"), fixture.source.files.get("atf-core/src/main/java/com/Example.java"));
        Path prefixed = fixture.write("native.xml", "<m:pmd xmlns:m=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.17.0\" timestamp=\"2026-01-01\"><m:file name=\""
                + fixture.main() + "\"><m:violation rule=\"Example\" beginline=\"1\">Review the contract</m:violation></m:file></m:pmd>");
        Assert.assertEquals(QualityAuditReports.analyzer("pmd", "atf-core", prefixed, fixture.source).get("observations"), 1);
        reject("QUALITY-XML", () -> fixture.report("pmd", "<file name=\"" + fixture.main() + "\"><violation xmlns=\"urn:other\" rule=\"Example\">Must be rejected</violation></file>"));
        String context = "<BugInstance type=\"EXAMPLE\"><LongMessage>Review the source</LongMessage><Class classname=\"com.Example\"><SourceLine sourcepath=\"com/Example.java\" start=\"1\"/></Class>";
        String direct = "<SourceLine sourcepath=\"com/Example.java\" start=\"7\" primary=\"true\"/>";
        String end = "</BugInstance><Errors errors=\"0\" missingClasses=\"0\"/><FindBugsSummary total_bugs=\"1\"/>";
        Map<?, ?> precise = (Map<?, ?>) ((List<?>) fixture.report("spotbugs", context + direct + end).get("findings")).get(0);
        Assert.assertEquals(precise.get("line"), "7");
        Assert.assertEquals(precise.get("locationKind"), "DIRECT_SOURCE_LINE");
        Map<?, ?> fallback = (Map<?, ?>) ((List<?>) fixture.report("spotbugs", context + end).get("findings")).get(0);
        Assert.assertEquals(fallback.get("line"), "1");
        Assert.assertEquals(fallback.get("locationKind"), "CLASS_OR_MEMBER_CONTEXT");
        Assert.assertEquals(fixture.report("pmd", "").get("observations"), 0);
    }

    @Test
    public void emptyWrongOrMalformedNativeReportsHaveOwnedHints() throws Exception {
        String external = fixture.write("external.txt", "PRIVATE COMPONENT INPUT").toUri().toString();
        for (String invalid : List.of("", "<pmd/>", "<other version=\"7.17.0\"/>", "<pmd>",
                "<!DOCTYPE pmd [<!ENTITY x SYSTEM '" + external + "'>]><pmd>&x;</pmd>")) {
            fixture.write("native.xml", invalid);
            reject("QUALITY", () -> QualityAuditReports.analyzer("pmd", "atf-core", fixture.base.resolve("native.xml"), fixture.source));
        }
        Assert.assertEquals(fixture.report("pmd", "").get("observations"), 0);
    }

    @Test
    public void processingErrorsAndMissingBytecodeAreIncomplete() throws Exception {
        for (String invalid : List.of("<configerror rule=\"Example\" msg=\"Missing configuration\"/>", "<error>Cannot parse source</error>")) {
            reject("QUALITY-PROCESSING", () -> fixture.report("pmd", invalid));
        }
        reject("QUALITY-PROCESSING", () -> fixture.report("spotbugs", "<Errors errors=\"1\" missingClasses=\"0\"/><FindBugsSummary total_bugs=\"0\"/>"));
        reject("QUALITY-PROCESSING", () -> fixture.report("spotbugs", "<Errors errors=\"0\" missingClasses=\"1\"/><FindBugsSummary total_bugs=\"0\"/>"));
        Assert.assertEquals(fixture.report("spotbugs", Fixture.EMPTY_SPOT).get("observations"), 0);
    }

    @Test
    public void nativeFileInventoriesMustContainBothSourceSets() throws Exception {
        reject("QUALITY-COVERAGE", () -> fixture.report("checkstyle", "<file name=\"" + fixture.main() + "\"/>"));
        reject("QUALITY-COVERAGE", () -> fixture.report("cpd", ""));
        Assert.assertEquals(fixture.report("checkstyle", fixture.files("name")).get("observations"), 0);
        reject("QUALITY-COVERAGE", () -> fixture.report("checkstyle", fixture.files("name") + fixture.files("name")));
        Assert.assertEquals(fixture.report("cpd", fixture.files("path")).get("observations"), 0);
        reject("QUALITY-SOURCE-LOCATION", () -> fixture.source.source("atf-core", "../outside.java", ""));
    }

    @Test
    public void duplicationGroupsNeedDistinctOwnedOccurrences() throws Exception {
        String duplicate = "<duplication tokens=\"100\"><file path=\"" + fixture.main() + "\" line=\"1\"/><file path=\"" + fixture.main() + "\" line=\"1\"/></duplication>";
        reject("QUALITY-XML", () -> fixture.report("cpd", fixture.files("path") + duplicate));
        Assert.assertEquals(fixture.report("cpd", fixture.files("path") + duplicate.replace("line=\"1\"/></duplication>", "line=\"9\"/></duplication>")).get("observations"), 1);
    }

    @Test
    public void governanceReconcilesEveryPinnedMethodAndNativeCounter() throws Exception {
        Path nativeFile = fixture.write("native.xml", Fixture.tests(0, 0));
        Assert.assertEquals(QualityAuditReports.governance(nativeFile, Fixture.EXPECTED).get("status"), "PASSED");
        fixture.write("native.xml", Fixture.tests(0, 0).replace("tests=\"3\"", "tests=\"0\""));
        reject("QUALITY-NATIVE-TESTS", () -> QualityAuditReports.governance(nativeFile, Fixture.EXPECTED));
        fixture.write("native.xml", Fixture.tests(0, 0).replace("sample", "different"));
        reject("QUALITY-NATIVE-TESTS", () -> QualityAuditReports.governance(nativeFile, Fixture.EXPECTED));
        fixture.write("native.xml", Fixture.tests(0, 0));
        Assert.assertEquals(QualityAuditReports.governance(nativeFile, Fixture.EXPECTED).get("tests"), 3);
    }

    @Test
    public void nativeFailuresAndSkipsNeverBecomePassed() throws Exception {
        for (String xml : List.of(Fixture.tests(1, 0), Fixture.tests(0, 1))) {
            Assert.assertEquals(QualityAuditReports.governance(fixture.write("native.xml", xml), Fixture.EXPECTED).get("status"), "GOVERNANCE_FAILED");
        }
        Assert.assertEquals(QualityAuditReports.governance(fixture.write("native.xml", Fixture.tests(0, 0)), Fixture.EXPECTED).get("status"), "PASSED");
    }

    @Test
    public void outputBoundariesRejectCheckoutAncestorsAndReuse() throws Exception {
        reject("QUALITY-OUTPUT", () -> QualityAuditInputs.reserveOutput(fixture.project, fixture.project.resolve("target/evidence")));
        reject("QUALITY-OUTPUT", () -> QualityAuditInputs.reserveOutput(fixture.project, fixture.base));
        Path output = QualityAuditInputs.reserveOutput(fixture.project, fixture.base.resolve("evidence with spaces " + (char) 0x03a9));
        Assert.assertTrue(Files.isDirectory(output));
        reject("QUALITY-OUTPUT", () -> QualityAuditInputs.reserveOutput(fixture.project, output));
        Path project = fixture.project.toRealPath();
        for (String invalid : List.of("../native.xml", "atf-core/../pom.xml", project.resolve("pom.xml").toString())) {
            reject("QUALITY-SOURCE-PATH", () -> QualityAuditInputs.checkedSource(project, invalid));
        }
        Assert.assertEquals(QualityAuditInputs.checkedSource(project, "atf-core/pom.xml"), project.resolve("atf-core/pom.xml"));
    }

    @Test
    public void sourceFreezeRejectsDirtyInputAndCommitDriftWithRepair() throws Exception {
        Path streamedSource = fixture.writeProject("streamed-source.txt", "a".repeat(1_000_000));
        fixture.git();
        Path output = Files.createDirectory(fixture.base.resolve("source-evidence"));
        QualityAuditInputs original = QualityAuditInputs.capture(fixture.project, output);
        Assert.assertEquals(original.files.get("streamed-source.txt"), "cdc76e5c9914fb9281a1c7e284d73e67f1809a48a497200e046d39ccc7112cd0");
        Assert.assertEquals(Files.mismatch(streamedSource, output.resolve("source/streamed-source.txt")), -1L);
        byte[] before = Files.readAllBytes(fixture.project.resolve("pom.xml"));
        Files.writeString(fixture.project.resolve("pom.xml"), "changed");
        reject("QUALITY-SOURCE-DRIFT", original::assertUnchanged);
        reject("QUALITY-SOURCE", () -> QualityAuditInputs.capture(fixture.project, Files.createDirectory(fixture.base.resolve("dirty"))));
        Files.write(fixture.project.resolve("pom.xml"), before);
        original.assertUnchanged();
        fixture.commit("--allow-empty");
        reject("QUALITY-SOURCE-DRIFT", original::assertUnchanged);
        QualityAuditInputs.capture(fixture.project, Files.createDirectory(fixture.base.resolve("recaptured"))).assertUnchanged();
    }

    @Test
    public void oneCheckoutAcceptsOneCooperatingWriter() throws Exception {
        Path file = fixture.base.resolve("writer.lock");
        try (FileChannel first = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileChannel second = FileChannel.open(file, StandardOpenOption.WRITE)) {
            try (FileLock held = QualityAudit.acquire(first)) {
                reject("QUALITY-LOCK", () -> QualityAudit.acquire(second));
            }
            try (FileLock repaired = QualityAudit.acquire(second)) {
                Assert.assertTrue(repaired.isValid());
            }
        }
    }

    @Test
    public void commandContractKeepsSelectionAndUtf8ArgumentsExplicit() throws Exception {
        Assert.assertEquals(QualityAudit.goals("governance").get(0), "-Dtest=" + String.join(",", QualityAuditReports.GOVERNANCE_CLASSES));
        Assert.assertTrue(QualityAudit.goals("pmd").containsAll(List.of("pmd:pmd", "pmd:cpd", "-DskipTests")));
        Assert.assertTrue(QualityAudit.argument(fixture.base.resolve("path with spaces " + (char) 0x03a9).toString()).endsWith((char) 0x03a9 + "\""));
        reject("QUALITY-ARGUMENT", () -> QualityAudit.argument("line\nbreak"));
        reject("QUALITY-ARGUMENT", () -> QualityAudit.options(new String[]{"--output", "one", "--output", "two"}));
        reject("QUALITY-ARGUMENT", () -> QualityAudit.options(new String[]{"--extra", "-Dskip"}));
        Assert.assertEquals(QualityAudit.options(new String[]{"--output", "one"}).get("--output"), "one");
        Path file = fixture.base.resolve("maven.properties");
        String path = fixture.base.resolve("Unicode " + (char) 0x03a9).toString();
        java.util.Properties values = new java.util.Properties();
        values.setProperty("output", path);
        try (java.io.Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            values.store(writer, "Component UTF-8 input");
        }
        Assert.assertEquals(atf.governance.maven.MavenAuditBootstrap.read(file).getProperty("output"), path);
        Assert.assertEquals(QualityAudit.options(new String[]{"--config", file.toString()}).get("--output"), path);
        Files.writeString(file, "output=one\noutput=two\n");
        reject("QUALITY-ARGUMENT", () -> QualityAudit.options(new String[]{"--config", file.toString()}));
    }

    @Test
    public void bootstrapIdentityBelongsToTheBuiltCheckout() throws Exception {
        Map<String, String> actual = QualityAudit.runnerClasses(GovernanceFiles.root());
        Set<String> expected = new java.util.LinkedHashSet<>();
        for (String name : List.of("QualityAudit", "QualityAudit$Executor", "QualityAudit$UniqueProperties", "QualityAuditInputs",
                "QualityAuditReports", "StaticAnalysisRules"))
            expected.add("com/atf/governance/" + name + ".class");
        expected.add("atf/governance/maven/MavenAuditBootstrap.class");
        var properties = GovernanceFiles.child(GovernanceFiles.pom(GovernanceFiles.root().resolve("pom.xml")), "properties");
        String kitVersion = GovernanceFiles.text(properties, "atf.governancekit.version", "");
        String coreVersion = GovernanceFiles.text(properties, "atf.governance.core.version", "");
        Assert.assertFalse(kitVersion.isBlank());
        Assert.assertFalse(coreVersion.isBlank());
        for (String artifact : List.of("atf-governance-kit-" + kitVersion, "atf-core-" + coreVersion))
            for (String extension : List.of(".jar", ".pom")) expected.add("lib/" + artifact + extension);
        Assert.assertEquals(actual.keySet(), expected, "Retain the six checkout classes, shared Maven bootstrap and both exact published archive/POM pairs");
        Assert.assertTrue(actual.values().stream().allMatch(hash -> hash.matches("[a-f0-9]{64}")));
        Files.createDirectories(fixture.project.resolve("atf-governance/target/classes"));
        reject("QUALITY-RUNNER", () -> QualityAudit.runnerClasses(fixture.project));
        Assert.assertEquals(QualityAudit.runnerClasses(GovernanceFiles.root()), actual);
    }

    @Test
    public void componentPipelinePreservesPreviousReportsAndCompletesAllProducers() throws Exception {
        fixture.pipeline();
        fixture.writeProject("atf-core/target/spotbugsXml.xml", "PREVIOUS");
        Assert.assertEquals(QualityAudit.run(fixture.options(), fixture::execute), 0);
        Assert.assertEquals(fixture.calls, List.of("governance", "spotbugs", "pmd", "checkstyle"));
        Assert.assertEquals(Files.readString(fixture.output.resolve("spotbugs/preexisting/atf-core/spotbugsXml.xml")), "PREVIOUS");
        Assert.assertTrue(Files.readString(fixture.output.resolve("run.json")).contains("\"status\":\"COMPLETE\""));
        Assert.assertTrue(Files.isRegularFile(fixture.output.resolve("toolchain.json")));
    }

    @Test
    public void failedAndMissingProducersStopWithIncompleteEvidence() throws Exception {
        fixture.pipeline();
        fixture.failPhase = "spotbugs";
        reject("QUALITY-PRODUCER", () -> QualityAudit.run(fixture.options(), fixture::execute));
        Assert.assertEquals(fixture.calls, List.of("governance", "spotbugs"));
        Assert.assertTrue(Files.readString(fixture.output.resolve("run.json")).contains("\"status\":\"INCOMPLETE\""));
        Assert.assertTrue(Files.isRegularFile(fixture.output.resolve("spotbugs/native/atf-core/spotbugsXml.xml")));
    }

    @Test
    public void missingNativeOutputsCannotReuseArchivedReports() throws Exception {
        fixture.pipeline();
        fixture.writeProject("atf-core/target/spotbugsXml.xml", "PREVIOUS");
        reject("QUALITY-REPORT", () -> QualityAudit.run(fixture.options(), (root, phase, home, repository, goals) ->
                phase.getFileName().toString().equals("spotbugs") ? 0 : fixture.execute(root, phase, home, repository, goals)));
        Assert.assertEquals(Files.readString(fixture.output.resolve("spotbugs/preexisting/atf-core/spotbugsXml.xml")), "PREVIOUS");
        Assert.assertFalse(Files.exists(fixture.output.resolve("spotbugs/native/atf-core/spotbugsXml.xml")));
        Assert.assertTrue(Files.readString(fixture.output.resolve("run.json")).contains("\"status\":\"INCOMPLETE\""));
    }

    @Test
    public void nativeTestFailureStopsBeforeAnalyzers() throws Exception {
        fixture.pipeline();
        Assert.assertEquals(QualityAudit.run(fixture.options(), (root, phase, home, repository, goals) -> {
            fixture.execute(root, phase, home, repository, goals);
            fixture.writeProject("atf-governance/target/surefire-reports/TEST-TestSuite.xml", Fixture.tests(1, 0));
            return 1;
        }), 1);
        Assert.assertEquals(fixture.calls, List.of("governance"));
        Assert.assertTrue(Files.readString(fixture.output.resolve("run.json")).contains("\"status\":\"GOVERNANCE_FAILED\""));
    }

    @Test
    public void sourceDriftStopsBeforePromotingAnalysis() throws Exception {
        fixture.pipeline();
        reject("QUALITY-SOURCE-DRIFT", () -> QualityAudit.run(fixture.options(), (root, phase, home, repository, goals) -> {
            int exit = fixture.execute(root, phase, home, repository, goals);
            Files.writeString(root.resolve("pom.xml"), "changed");
            return exit;
        }));
        Assert.assertEquals(fixture.calls, List.of("governance"));
        Assert.assertTrue(Files.readString(fixture.output.resolve("run.json")).contains("\"status\":\"INCOMPLETE\""));
    }

    @Test
    public void gitTimeoutStopsDescendantBeforeDeletingRedirectedOutput() throws Exception {
        Path owner = fixture.base.resolve("launcher.pid");
        Path descendant = fixture.base.resolve("descendant.pid");
        try {
            IOException failed = Assert.expectThrows(IOException.class,
                    () -> QualityAuditInputs.git(gitWitness("launcher"), Duration.ofSeconds(30)));
            Assert.assertTrue(failed.getMessage().contains("QUALITY-GIT"), failed.toString());
            Assert.assertTrue(failed.getMessage().contains("Restore responsive local Git access"), failed.toString());
            Throwable[] suppressed = failed.getSuppressed();
            String witness = suppressed.length == 0 ? "" : gitWitnessContext(owner, descendant);
            Assert.assertEquals(suppressed.length, 0,
                    "Termination and output cleanup must complete. Suppressed exceptions "
                            + Stream.of(suppressed).map(error -> error.getClass().getName() + ": " + error.getMessage()).toList()
                            + witness);
            Assert.assertTrue(Files.isRegularFile(owner), "The launcher was started");
            Assert.assertTrue(Files.isRegularFile(descendant), "The descendant opened the inherited output");
            Assert.assertFalse(witnessAlive(owner), "The launcher must have exited");
            Assert.assertFalse(witnessAlive(descendant), "The descendant must have released the output");
            try (Stream<Path> files = Files.list(fixture.project.resolve("target"))) {
                Assert.assertFalse(files.anyMatch(GitWitness::isOutput), "Remove the released Git output");
            }
        } finally {
            stopWitness(descendant);
            stopWitness(owner);
        }
    }

    @Test
    public void gitExitRemainsPrimaryWhenDeletingOutputFails() throws Exception {
        IOException failed = Assert.expectThrows(IOException.class,
                () -> QualityAuditInputs.git(gitWitness("undeletable"), Duration.ofSeconds(30)));
        Assert.assertTrue(failed.getMessage().contains("QUALITY-GIT"), failed.toString());
        Assert.assertTrue(failed.getMessage().contains("Git exited with code 17"), failed.toString());
        Assert.assertEquals(failed.getSuppressed().length, 1, "Keep the failed deletion as secondary evidence");
        Assert.assertTrue(failed.getSuppressed()[0] instanceof FileSystemException, failed.toString());
        Assert.assertTrue(failed.getSuppressed()[0].getMessage().contains("quality-git-"), failed.toString());
    }

    private ProcessBuilder gitWitness(String mode) throws Exception {
        return new ProcessBuilder(GitWitness.command(fixture.base, mode)).directory(fixture.project.toFile());
    }

    private static String gitWitnessContext(Path launcher, Path descendant) {
        var observedAt = java.time.Instant.now();
        var markers = Stream.of(launcher, descendant).map(marker -> {
            try {
                return marker.getFileName() + "=" + Files.readString(marker).strip();
            } catch (IOException unavailable) {
                return marker.getFileName() + "=unavailable (" + unavailable.getClass().getSimpleName() + ")";
            }
        }).toList();
        return " Observed UTC " + observedAt + " with witness markers " + markers + ".";
    }

    private static boolean witnessAlive(Path marker) throws IOException {
        return ProcessHandle.of(Long.parseLong(Files.readString(marker))).filter(ProcessHandle::isAlive).isPresent();
    }

    private static void stopWitness(Path marker) throws Exception {
        if (Files.isRegularFile(marker)) {
            var process = ProcessHandle.of(Long.parseLong(Files.readString(marker))).filter(ProcessHandle::isAlive);
            if (process.isPresent()) {
                process.get().destroyForcibly();
                process.get().onExit().get(5, TimeUnit.SECONDS);
            }
        }
    }

    static final class GitWitness {
        static boolean isOutput(Path file) {
            return file.getFileName().toString().startsWith("quality-git-");
        }

        static List<String> command(Path base, String mode) throws Exception {
            String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
            Path java = Path.of(System.getProperty("java.home"), "bin", executable);
            Path classes = Path.of(GitWitness.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return List.of(java.toString(), "-cp", classes.toString(), GitWitness.class.getName(), base.toString(), mode);
        }

        public static void main(String[] args) throws Exception {
            Path base = Path.of(args[0]);
            switch (args[1]) {
                case "launcher" -> {
                    Files.writeString(base.resolve("launcher.pid"), Long.toString(ProcessHandle.current().pid()));
                    Process child = new ProcessBuilder(command(base, "descendant")).inheritIO().start();
                    child.waitFor();
                }
                case "descendant" -> {
                    System.out.println("Inherited Git output is open.");
                    Files.writeString(base.resolve("descendant.pid"), Long.toString(ProcessHandle.current().pid()));
                    Thread.sleep(Duration.ofSeconds(60));
                }
                case "undeletable" -> {
                    Path log;
                    try (Stream<Path> files = Files.list(Path.of("target"))) {
                        log = files.filter(GitWitness::isOutput).findFirst().orElseThrow();
                    }
                    if (System.getProperty("os.name").startsWith("Windows")) {
                        Files.setAttribute(log, "dos:readonly", true);
                    } else {
                        Files.delete(log);
                        Files.createDirectory(log);
                        Files.writeString(log.resolve("retained"), "Deletion witness");
                    }
                    System.exit(17);
                }
                default -> throw new IllegalArgumentException("Unknown Git witness mode");
            }
        }
    }

    private static void reject(String code, org.testng.Assert.ThrowingRunnable action) {
        Exception failure = Assert.expectThrows(Exception.class, action);
        Assert.assertTrue(failure.getMessage().contains(code), failure.toString());
        Assert.assertTrue(failure.getMessage().contains("Repair hint:"), failure.toString());
        Assert.assertTrue(failure.getMessage().contains("docs/quality/Static_Analysis.md"), failure.toString());
    }

    private static final class Fixture implements AutoCloseable {
        static final String EMPTY_SPOT = "<Errors errors=\"0\" missingClasses=\"0\"/><FindBugsSummary total_bugs=\"0\"/>";
        static final Set<String> EXPECTED = QualityAuditReports.GOVERNANCE_CLASSES.stream().map(type -> type + "#sample").collect(Collectors.toSet());
        final Path base = Files.createTempDirectory("quality-audit-component-");
        final Path project = Files.createDirectory(base.resolve("project with spaces"));
        final Path output = base.resolve("evidence");
        final List<String> calls = new ArrayList<>();
        QualityAuditInputs source;
        String failPhase = "";

        Fixture() throws Exception {
            writeProject("pom.xml", "<project><modules><module>atf-core</module></modules></project>");
            writeProject(".gitignore", "/target/\n**/target/\n");
            writeProject("atf-core/pom.xml", "<project/>");
            writeProject("atf-core/src/main/java/com/Example.java", "package com; class Example { }");
            writeProject("atf-core/src/test/java/com/ExampleTest.java", "package com; class ExampleTest { }");
            source = snapshot("atf-core");
        }

        QualityAuditInputs snapshot(String module) throws Exception {
            Map<String, String> files = new LinkedHashMap<>();
            for (String area : List.of("main", "test")) {
                String file = module + "/src/" + area + "/java/com/Example" + (area.equals("test") ? "Test" : "") + ".java";
                files.put(file, CanonicalFiles.digest(project.resolve(file)));
            }
            return new QualityAuditInputs(project.toRealPath(), "a".repeat(40), List.of(module), files);
        }

        String main() { return project.resolve("atf-core/src/main/java/com/Example.java").toString().replace('\\', '/'); }
        String files(String attribute) {
            return source.files.keySet().stream().map(file -> "<file " + attribute + "=\"" + project.resolve(file).toString().replace('\\', '/') + "\"/>").collect(Collectors.joining());
        }

        Map<String, Object> report(String tool, String body) throws Exception {
            return QualityAuditReports.analyzer(tool, "atf-core", write("native.xml", nativeXml(tool, "atf-core", body)), source);
        }

        String nativeXml(String tool, String module, String body) {
            String header = Map.of("pmd", "pmd xmlns=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.17.0\" timestamp=\"2026-01-01\"",
                    "cpd", "pmd-cpd xmlns=\"https://pmd-code.org/schema/cpd-report\" pmdVersion=\"7.17.0\"",
                    "checkstyle", "checkstyle version=\"14.5.0\"", "spotbugs", "BugCollection version=\"4.10.5\"").get(tool);
            String projectXml = "spotbugs".equals(tool) ? "<Project><Jar>" + project.resolve(module + "/target/classes") + "</Jar><Jar>"
                    + project.resolve(module + "/target/test-classes") + "</Jar></Project>" : "";
            return '<' + header + '>' + projectXml + body + "</" + header.split(" ")[0] + '>';
        }

        Path write(String file, String text) throws Exception {
            Path result = base.resolve(file);
            Files.createDirectories(result.getParent());
            Files.writeString(result, text, StandardCharsets.UTF_8);
            return result;
        }

        Path writeProject(String file, String text) throws Exception { return write("project with spaces/" + file, text); }

        void git() throws Exception {
            QualityAuditInputs.git(project, "init");
            QualityAuditInputs.git(project, "add", "--all");
            commit();
        }

        void commit(String... extra) throws Exception {
            List<String> args = new ArrayList<>(List.of("-c", "user.name=Quality Component", "-c", "user.email=quality@example.invalid", "-c", "commit.gpgsign=false",
                    "-c", "core.hooksPath=" + base.resolve("no-hooks"), "commit", "-m", "Component input"));
            args.addAll(List.of(extra));
            QualityAuditInputs.git(project, args.toArray(new String[0]));
        }

        void pipeline() throws Exception {
            Path live = GovernanceFiles.root();
            writeProject("pom.xml", Files.readString(live.resolve("pom.xml")));
            for (String module : List.of("atf-core", "atf-api", "atf-playwright", "atf-selenium", "atf-reporting", "atf-governance", "atf-tests")) {
                writeProject(module + "/pom.xml", Files.readString(live.resolve(module + "/pom.xml")));
                writeProject(module + "/src/main/java/com/Example.java", "package com; class Example { }");
                writeProject(module + "/src/test/java/com/ExampleTest.java", "package com; class ExampleTest { }");
            }
            for (String file : List.of("config/quality/pmd.xml", "config/quality/checkstyle.xml")) {
                writeProject(file, Files.readString(live.resolve(file)));
            }
            writeProject(TestMethodInventoryRules.INVENTORY, EXPECTED.stream().map(key -> key + "()\n").collect(Collectors.joining()));
            write("maven/bin/m2.conf", "Component installation marker");
            for (String jar : List.of("com/github/spotbugs/spotbugs-maven-plugin/4.10.5.0/spotbugs-maven-plugin-4.10.5.0.jar", "com/github/spotbugs/spotbugs/4.10.5/spotbugs-4.10.5.jar",
                    "org/apache/maven/plugins/maven-pmd-plugin/3.28.0/maven-pmd-plugin-3.28.0.jar", "net/sourceforge/pmd/pmd-java/7.17.0/pmd-java-7.17.0.jar", "net/sourceforge/pmd/pmd-core/7.17.0/pmd-core-7.17.0.jar",
                    "org/apache/maven/plugins/maven-checkstyle-plugin/3.6.0/maven-checkstyle-plugin-3.6.0.jar", "com/puppycrawl/tools/checkstyle/14.5.0/checkstyle-14.5.0.jar", "com/tngtech/archunit/archunit/1.5.1/archunit-1.5.1.jar")) {
                write("repository/" + jar, "Synthetic component artifact, not an analyzer distribution");
            }
            git();
        }

        Map<String, String> options() {
            return Map.of("--root", project.toString(), "--output", output.toString(), "--maven-home", base.resolve("maven").toString(), "--maven-repo", base.resolve("repository").toString());
        }

        int execute(Path root, Path phase, Path home, Path repository, List<String> goals) throws Exception {
            String name = phase.getFileName().toString();
            calls.add(name);
            Files.writeString(phase.resolve("maven.log"), "Synthetic component executor; no Maven tool or product execution.\n");
            if ("governance".equals(name)) {
                writeProject("atf-governance/target/surefire-reports/TEST-TestSuite.xml", tests(0, 0));
            } else {
                for (String module : List.of("atf-core", "atf-api", "atf-playwright", "atf-selenium", "atf-reporting", "atf-governance", "atf-tests")) {
                    source = snapshot(module);
                    for (String tool : name.equals("pmd") ? List.of("pmd", "cpd") : List.of(name)) {
                        String filename = Map.of("spotbugs", "spotbugsXml.xml", "pmd", "pmd.xml", "cpd", "cpd.xml", "checkstyle", "checkstyle-result.xml").get(tool);
                        writeProject(module + "/target/" + filename, nativeXml(tool, module, "spotbugs".equals(tool) ? EMPTY_SPOT
                                : "pmd".equals(tool) ? "" : files("cpd".equals(tool) ? "path" : "name")));
                    }
                }
            }
            return name.equals(failPhase) ? 1 : 0;
        }

        static String tests(int failures, int skipped) {
            List<String> types = QualityAuditReports.GOVERNANCE_CLASSES;
            StringBuilder xml = new StringBuilder("<testsuite tests=\"3\" failures=\"").append(failures).append("\" errors=\"0\" skipped=\"").append(skipped).append("\">");
            for (int index = 0; index < types.size(); index++) {
                xml.append("<testcase classname=\"").append(types.get(index)).append("\" name=\"sample\">");
                if (index == 0 && failures != 0) { xml.append("<failure/>"); }
                if (index == 0 && skipped != 0) { xml.append("<skipped/>"); }
                xml.append("</testcase>");
            }
            return xml.append("</testsuite>").toString();
        }

        @Override
        public void close() throws Exception {
            Path temporary = Path.of(System.getProperty("java.io.tmpdir")).toRealPath();
            QualityAuditInputs.require(base.toRealPath().startsWith(temporary) && !base.toRealPath().equals(temporary)
                    && base.getFileName().toString().startsWith("quality-audit-component-"), "QUALITY-CLEANUP", "Remove only the allocated component fixture.");
            try (Stream<Path> files = Files.walk(base)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).collect(Collectors.toList())) {
                    if (System.getProperty("os.name").startsWith("Windows") && Files.isRegularFile(file)) {
                        Files.setAttribute(file, "dos:readonly", false, java.nio.file.LinkOption.NOFOLLOW_LINKS);
                    }
                    Files.delete(file);
                }
            }
        }
    }
}
