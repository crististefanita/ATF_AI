package com.atf.governance.review;

import com.atf.governance.documentation.DocumentationPresentationRules;
import com.atf.governance.documentation.DiagramStyleRules;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Proves source admission, shared-rule calibration and honest native outcomes without an application or browser. */
public class ProjectGovernanceTest {
    private Path allocation;
    private Path root;
    private final java.util.List<Process> children = new java.util.ArrayList<>();

    @BeforeMethod(alwaysRun = true)
    public void allocateSourceAndEvidenceBoundary() throws Exception {
        allocation = Files.createTempDirectory("atf-project-review Ω ");
        root = Files.createDirectory(allocation.resolve("project"));
        write("pom.xml", "<project><modelVersion>4.0.0</modelVersion></project>");
        write("README.md", "# Example\n\nA small project owns a clear contract.\n");
        write("module/src/main/java/example/Owner.java", "package example; public class Owner {}\n");
    }

    @AfterMethod(alwaysRun = true)
    public void releaseOnlyTheAllocatedFixture() throws Exception {
        for (Process child : children) if (child.isAlive()) {
            child.descendants().forEach(ProcessHandle::destroyForcibly);
            child.destroyForcibly();
            if (!child.waitFor(10, TimeUnit.SECONDS)) {
                throw new IOException("Owned child remains active; retain its fixture before deletion: " + allocation);
            }
        }
        children.clear();
        Path owned = allocation;
        allocation = null;
        root = null;
        if (owned != null) try (var files = Files.walk(owned)) {
            for (Path file : files.sorted(Comparator.reverseOrder()).collect(java.util.stream.Collectors.toList())) Files.delete(file);
        }
    }

    @Test
    public void admissionRejectsMissingEmptyAndForeignRootsUntilTheirRealRepair() throws Exception {
        Assert.expectThrows(IOException.class, () -> ProjectReviewInputs.root(root.resolve("missing")));
        write("pom.xml", "<foreign/>");
        Assert.expectThrows(IOException.class, () -> ProjectReviewInputs.root(root));
        write("pom.xml", "<!DOCTYPE project [<!ENTITY x SYSTEM '" + root.resolve("external.xml").toUri() + "'>]><project>&x;</project>");
        Assert.expectThrows(IOException.class, () -> ProjectReviewInputs.root(root));
        write("pom.xml", "<project/>");
        Files.delete(root.resolve("module/src/main/java/example/Owner.java"));
        Assert.expectThrows(IOException.class, () -> ProjectReviewInputs.capture(root));
        write("module/src/main/java/example/Owner.java", "package example; class Owner {}\n");
        Assert.assertEquals(ProjectReviewInputs.capture(root).size(), 3);
    }

    @Test
    public void outputCannotOverwriteEvidenceOrWriteInsideTheReviewedProject() throws Exception {
        Path prior = Files.createDirectory(allocation.resolve("prior"));
        Files.writeString(prior.resolve("keep.txt"), "original");
        for (Path invalid : List.of(prior, root.resolve("evidence"), allocation.resolve("absent/output")))
            Assert.expectThrows(IOException.class, () -> ProjectReviewInputs.output(root, invalid));
        Assert.assertEquals(Files.readString(prior.resolve("keep.txt")), "original");
        Assert.assertTrue(Files.isDirectory(ProjectReviewInputs.output(root, allocation.resolve("new evidence Ω"))));
    }

    @Test
    public void discoveryIncludesAuthoredNonstandardSourcesAndPrunesGeneratedBoundaries() throws Exception {
        write("consumer/src/atf/custom/Local.java", "package atf.custom; class Local {}\n");
        String consumerModel = "<project><build><sourceDirectory>code/main</sourceDirectory>"
                + "<testSourceDirectory>verification/local</testSourceDirectory></build></project>";
        write("consumer/pom.xml", consumerModel);
        write("consumer/code/main/Example.java", "class Example {}\n");
        write("consumer/verification/local/target/Contract.java", "package target; class Contract {}\n");
        write("consumer/verification/unowned/NotSource.java", "not Java");
        for (String prefix : List.of("module/target", "node_modules", "release", "lib", "artifacts"))
            write(prefix + "/src/Bad.java", "not Java");
        Map<String, String> captured = ProjectReviewInputs.capture(root);
        Assert.assertTrue(captured.containsKey("consumer/src/atf/custom/Local.java"));
        Assert.assertEquals(captured.get("consumer/pom.xml"), consumerModel);
        Assert.assertTrue(captured.containsKey("consumer/code/main/Example.java"));
        Assert.assertTrue(captured.containsKey("consumer/verification/local/target/Contract.java"));
        Assert.assertEquals(captured.keySet().stream().filter(name -> name.endsWith(".java")).count(), 4L);
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("review")), 0);
        String nested = "module/src/main/java/example/target/Nested.java";
        write(nested, "package example.target; class Nested {\n// pentru configurare\n}\n");
        write("module/src/test/resources/target/README.md", "# Resource contract\n\nChoose a contract. Inspect its owner. Retain the result. Explain its limits.\n");
        write("module/src/test/resources/.git/README.md", "# Excluded metadata\n");
        captured = ProjectReviewInputs.capture(root);
        Assert.assertTrue(captured.containsKey(nested), "A legal package name must not hide authored Java.");
        Assert.assertTrue(captured.containsKey("module/src/test/resources/target/README.md"));
        Assert.assertFalse(captured.containsKey("module/src/test/resources/.git/README.md"));
        Path namedSource = allocation.resolve("named-source");
        Assert.assertEquals(ProjectGovernance.run(root, namedSource), 1);
        String report = Files.readString(namedSource.resolve("review.json"));
        Assert.assertTrue(report.contains("PORT-JAVA-LANGUAGE"));
        Assert.assertTrue(report.contains("DOC-PROSE-DENSE"));
        write(nested, "package example.target; class Nested { void broken( }\n");
        Path malformed = allocation.resolve("named-syntax");
        Assert.assertEquals(ProjectGovernance.run(root, malformed), 2);
        Assert.assertTrue(Files.readString(malformed.resolve("review.json")).contains("PORT-SYNTAX"));
        write(nested, "package example.target; class Nested {}\n");
        write("module/src/test/resources/target/README.md", "# Resource contract\n\nAn authored resource retains its owner.\n");
        write("consumer/pom.xml", consumerModel.replace("verification/local", "../foreign"));
        Path escaped = allocation.resolve("escaped-source");
        Assert.assertEquals(ProjectGovernance.run(root, escaped), 2);
        Assert.assertTrue(Files.readString(escaped.resolve("review.json")).contains("GOV-SOURCE-ESCAPE"));
        write("consumer/pom.xml", consumerModel);
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("named-repaired")), 0);
    }

    @Test
    public void malformedJavaIsIncompleteAndCannotBecomeAnEmptySuccessfulReview() throws Exception {
        write("module/src/main/java/example/Owner.java", "package example; class Owner { void broken( }\n");
        Path out = allocation.resolve("bad");
        Assert.assertEquals(ProjectGovernance.run(root, out), 2);
        Assert.assertTrue(Files.readString(out.resolve("review.json")).contains("PORT-SYNTAX"));
        Assert.assertTrue(Files.readString(out.resolve("review.json")).contains("INCOMPLETE"));
        write("module/src/main/java/example/Owner.java", "package example; class Owner {}\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("repaired")), 0);
        write("module/src/main/java/example/Owner.java", "package example; import absent.library.Subject; class Owner { Subject value; }\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("unresolved")), 0,
                "Syntax review must not execute foreign plugins, processors or resolve project dependencies.");
    }

    @Test
    public void commentsAreReviewedWhileLocalizedStringsRemainTestData() throws Exception {
        write("module/src/main/java/example/Owner.java", "package example; class Owner {\n// pentru configurare\nString label = \"pentru configurare\";\n}\n");
        Path out = allocation.resolve("comment");
        Assert.assertEquals(ProjectGovernance.run(root, out), 1);
        String report = Files.readString(out.resolve("review.json"));
        Assert.assertTrue(report.contains("PORT-JAVA-LANGUAGE"));
        Assert.assertTrue(report.contains("repairHint"));
        Assert.assertTrue(report.contains("meaning"));
        Assert.assertTrue(report.contains("recheck"));
        write("module/src/main/java/example/Owner.java", "package example; class Owner {\n// Select configuration.\nString label = \"pentru configurare\";\n}\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("english")), 0);
    }

    @Test
    public void sharedDiagramControlsRemainActiveWithoutImposingLocalModuleSchemas() throws Exception {
        String diagram = "# Example\n\n```mermaid\nflowchart TB\nA[Intent] --> B[Evidence]\n```\n";
        write("README.md", diagram);
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("vertical")), 1);
        String report = Files.readString(allocation.resolve("vertical/review.json"));
        Assert.assertTrue(report.contains("DOC-DIAGRAM-ORIENTATION"));
        Assert.assertTrue(report.contains("DOC-DIAGRAM-DISCLOSURE"));
        String repair = diagram.replace("flowchart TB", DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR")
                .replace("A[Intent] --> B[Evidence]", "A[Intent] -->|guides| B[Evidence]")
                + "\n<details>\n<summary>Legend: evidence direction</summary>\n\n- Arrows connect intent to observed evidence.\n- Local observations retain their fixture boundary.\n</details>\n";
        write("README.md", repair);
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("horizontal")), 0);
        Assert.assertTrue(DocumentationPresentationRules.validatePortable("atf-core/README.md", List.of(repair.split("\\R", -1))).isEmpty(),
                "A foreign module name cannot import ATF_AI's overview or technology schema.");
        String targetStyle = repair.replace("font-size: 14px", "font-size: 12px").replace("```", "~~~");
        write("README.md", targetStyle);
        Path editorial = allocation.resolve("target-style");
        Assert.assertEquals(ProjectGovernance.run(root, editorial), 1,
                "A different target style remains an advisory candidate, including tilde fences.");
        String editorialReport = Files.readString(editorial.resolve("review.json"));
        Assert.assertTrue(editorialReport.contains("DOC-DIAGRAM-STYLE"));
        Assert.assertTrue(editorialReport.contains("REVIEW_REQUIRED"));
        Assert.assertTrue(editorialReport.contains("\"severity\":\"REVIEW\""));
        Assert.assertTrue(editorialReport.contains("\"error\":null"));
        Assert.assertEquals(Files.readString(editorial.resolve("source/README.md")), targetStyle,
                "Calibration cannot rewrite the target's style to manufacture a passing review.");
    }

    @Test
    public void denseProseAndUncollapsedCommandsHaveIndependentRealRepairs() throws Exception {
        write("README.md", "# Example\n\nChoose a contract. Inspect its owner. Retain the result. Explain its limits.\n\n```powershell\nmvn test\n```\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("dense")), 1);
        String report = Files.readString(allocation.resolve("dense/review.json"));
        Assert.assertTrue(report.contains("DOC-PROSE-DENSE"));
        Assert.assertTrue(report.contains("DOC-COMMAND-DISCLOSURE"));
        write("README.md", "# Example\n\n- Choose a contract.\n- Inspect its owner.\n- Retain the result.\n- Explain its limits.\n\n<details>\n<summary>Run local checks</summary>\n\n```powershell\nmvn test\n```\n\n</details>\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("concise")), 0);
    }

    @Test
    public void cohesionCandidatesRetainIdentitiesAndCannotHideGrowthOrSubstitution() throws Exception {
        for (int index = 1; index <= 8; index++) write("module/src/main/java/example/Type" + index + ".java", "package example; class Type" + index + " {}\n");
        Path first = allocation.resolve("nine");
        Assert.assertEquals(ProjectGovernance.run(root, first), 1);
        String nine = Files.readString(first.resolve("review.json"));
        Assert.assertTrue(nine.contains("9 top-level declarations"));
        Assert.assertTrue(nine.contains("Owner.java#Owner"));
        Map<String, String> captured = ProjectReviewInputs.capture(root);
        Path relocated = Files.createDirectory(allocation.resolve("relocated project Ω"));
        for (var entry : captured.entrySet()) {
            Path file = relocated.resolve(entry.getKey());
            Files.createDirectories(file.getParent());
            Files.writeString(file, entry.getValue());
        }
        Assert.assertEquals(ProjectJavaRules.inspect(relocated, captured), ProjectJavaRules.inspect(root, captured),
                "The same source identities must produce the same candidates at a different checkout path.");
        write("module/src/main/java/example/NewType.java", "package example; class NewType {}\n");
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("ten")), 1);
        Assert.assertTrue(Files.readString(allocation.resolve("ten/review.json")).contains("10 top-level declarations"));
        Files.delete(root.resolve("module/src/main/java/example/Owner.java"));
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("substitution")), 1);
        String substituted = Files.readString(allocation.resolve("substitution/review.json"));
        Assert.assertTrue(substituted.contains("NewType.java#NewType"));
        Assert.assertFalse(substituted.contains("Owner.java#Owner"));
        Files.delete(root.resolve("module/src/main/java/example/NewType.java"));
        Assert.assertEquals(ProjectGovernance.run(root, allocation.resolve("eight")), 0);

        String bundled = "module/src/main/java/example/Bundle#types.java";
        Files.move(root.resolve("module/src/main/java/example/Type1.java"), root.resolve(bundled));
        write(bundled, "package example; class Type1 {} class ContextualRule {} class RuleDefinition {}\n");
        Map<String, String> bundledSource = ProjectReviewInputs.capture(root);
        List<Map<String, Object>> candidates = ProjectJavaRules.inspect(root, bundledSource);
        Assert.assertEquals(candidates.size(), 1);
        Map<String, Object> candidate = candidates.get(0);
        Assert.assertEquals(candidate.get("path"), bundled, "A hash in a real source filename is not a type separator.");
        Assert.assertTrue(bundledSource.containsKey((String) candidate.get("path")));
        Map<?, ?> evidence = (Map<?, ?>) candidate.get("evidence");
        Assert.assertNotNull(evidence, "Adoption needs declared metric units and source identities.");
        Assert.assertEquals(evidence.get("metric"), "TOP_LEVEL_DECLARATIONS");
        Assert.assertEquals(evidence.get("value"), 10);
        Assert.assertEquals(evidence.get("sourceFileCount"), 8);
        List<?> declarations = (List<?>) evidence.get("declarations");
        Assert.assertEquals(declarations.size(), 10);
        Assert.assertEquals(declarations.stream().filter(value -> bundled.equals(((Map<?, ?>) value).get("path"))).count(), 3L);
        Assert.assertTrue(declarations.contains(Map.of("path", bundled, "type", "ContextualRule")));
        write(bundled, "package example; class Type1 {} class ContextualRule {} class ReplacementDefinition {}\n");
        Object replaced = ProjectJavaRules.inspect(root, ProjectReviewInputs.capture(root)).get(0).get("evidence");
        List<?> changed = (List<?>) ((Map<?, ?>) replaced).get("declarations");
        Assert.assertTrue(changed.contains(Map.of("path", bundled, "type", "ReplacementDefinition")));
        Assert.assertFalse(changed.contains(Map.of("path", bundled, "type", "RuleDefinition")));
        write(bundled, "package example; class Type1 {}\n");
        Assert.assertTrue(ProjectJavaRules.inspect(root, ProjectReviewInputs.capture(root)).isEmpty());
    }

    @Test
    public void sourceEvidenceRetainsExactUtf8BytesAndJsonEscapes() throws Exception {
        String text = "# Example\n\nA clear contract uses \"quoted\" text and Ω.\n";
        write("README.md", text);
        Path out = allocation.resolve("bytes Ω");
        Assert.assertEquals(ProjectGovernance.run(root, out), 0);
        Assert.assertEquals(Files.readAllBytes(out.resolve("source/README.md")), Files.readAllBytes(root.resolve("README.md")));
        Assert.assertTrue(Files.readString(out.resolve("source.json")).contains(ProjectReviewInputs.sha(text)));
        Assert.assertEquals(ProjectReviewInputs.json("\"\\\n\tΩ"), "\"\\\"\\\\\\u000a\\u0009Ω\"");
        Map<String, String> before = ProjectReviewInputs.capture(root);
        write("README.md", text + "\nA changed input requires fresh evidence.\n");
        Assert.assertNotEquals(ProjectReviewInputs.capture(root), before);
        Path refreshed = allocation.resolve("fresh bytes Ω");
        Assert.assertEquals(ProjectGovernance.run(root, refreshed), 0);
        String changedHash = ProjectReviewInputs.sha(Files.readString(root.resolve("README.md")));
        Assert.assertNotEquals(changedHash, ProjectReviewInputs.sha(text));
        Assert.assertTrue(Files.readString(refreshed.resolve("source.json")).contains(changedHash));
        Assert.assertEquals(Files.readString(out.resolve("source/README.md")), text,
                "A fresh review cannot rewrite the source supporting an earlier triage decision.");
    }

    @Test
    public void nativeEntryUsesOnlyTheRuleClassesAndDistinguishesAdmissionFromReview() throws Exception {
        assertCleanupRetainsAnUnreleasedChild();
        Path classes = Path.of(ProjectGovernance.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        String classpath = java.util.stream.Stream.of(classes,
                atf.governance.LibraryIdentity.loaded(atf.governance.jvm.JavaSourceContext.class).location(),
                atf.governance.LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class).location())
                .map(Path::toString).collect(java.util.stream.Collectors.joining(java.io.File.pathSeparator));
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path java = Path.of(System.getProperty("java.home"), "bin", executable);
        Path log = allocation.resolve("native.txt");
        Path out = allocation.resolve("native evidence Ω");
        Files.writeString(allocation.resolve("portable.properties"), "root=" + root.toString().replace('\\', '/')
                + "\nout=" + out.toString().replace('\\', '/') + "\n");
        Process child = new ProcessBuilder(java.toString(), "-cp", classpath, ProjectGovernance.class.getName(),
                "--config", "portable.properties").directory(allocation.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        children.add(child);
        Assert.assertTrue(child.waitFor(45, TimeUnit.SECONDS), "The owned source-review child must finish within 45 seconds.");
        Assert.assertEquals(child.exitValue(), 0, Files.readString(log));
        Assert.assertTrue(Files.readString(out.resolve("review.json")).contains("NO_CANDIDATES"));
        Files.writeString(allocation.resolve("invalid.properties"), "root=" + root.resolve("missing").toString().replace('\\', '/')
                + "\nout=" + allocation.resolve("missing-out").toString().replace('\\', '/') + "\n");
        Process invalid = new ProcessBuilder(java.toString(), "-cp", classpath, ProjectGovernance.class.getName(),
                "--config", "invalid.properties").directory(allocation.toFile())
                .redirectErrorStream(true).redirectOutput(allocation.resolve("invalid.txt").toFile()).start();
        children.add(invalid);
        Assert.assertTrue(invalid.waitFor(45, TimeUnit.SECONDS));
        Assert.assertEquals(invalid.exitValue(), 2);
        Assert.assertFalse(Files.exists(allocation.resolve("missing-out")));
    }

    private void assertCleanupRetainsAnUnreleasedChild() throws Exception {
        UnreleasedProcess child = new UnreleasedProcess();
        children.add(child);
        Path owned = allocation;
        IOException failure = Assert.expectThrows(IOException.class, this::releaseOnlyTheAllocatedFixture);
        Assert.assertTrue(failure.getMessage().contains("retain its fixture before deletion"));
        Assert.assertEquals(allocation, owned, "A refused cleanup must retain its owned boundary");
        Assert.assertTrue(Files.isRegularFile(root.resolve("module/src/main/java/example/Owner.java")));
        Assert.assertTrue(child.stopRequested, "Cleanup must request termination before refusing deletion");
        child.active = false;
        releaseOnlyTheAllocatedFixture();
        Assert.assertFalse(Files.exists(owned), "An exited child permits cleanup of only its fixture");
        allocateSourceAndEvidenceBoundary();
    }

    private static final class UnreleasedProcess extends Process {
        private boolean active = true;
        private boolean stopRequested;
        @Override public boolean isAlive() { return active; }
        @Override public Process destroyForcibly() { stopRequested = true; return this; }
        @Override public boolean waitFor(long timeout, TimeUnit unit) { return !active; }
        @Override public int waitFor() { throw new UnsupportedOperationException("Use the bounded process wait"); }
        @Override public int exitValue() { if (active) throw new IllegalThreadStateException("Still active"); return 0; }
        @Override public void destroy() { stopRequested = true; }
        @Override public java.util.stream.Stream<ProcessHandle> descendants() { return java.util.stream.Stream.empty(); }
        @Override public java.io.InputStream getInputStream() { return java.io.InputStream.nullInputStream(); }
        @Override public java.io.InputStream getErrorStream() { return java.io.InputStream.nullInputStream(); }
        @Override public java.io.OutputStream getOutputStream() { return java.io.OutputStream.nullOutputStream(); }
    }

    @Test
    public void utf8OptionsRetainFullPathsAndRejectAmbiguousKeys() throws Exception {
        Path config = allocation.resolve("options.properties");
        String valid = "root=" + root.toString().replace('\\', '/') + "\nout=" + allocation.resolve("evidence Ω").toString().replace('\\', '/') + "\n";
        Files.writeString(config, valid);
        Assert.assertEquals(Path.of(ProjectReviewInputs.options(config).get("root")), root);
        Assert.assertTrue(ProjectReviewInputs.options(config).get("out").contains("Ω"));
        for (String invalid : List.of(valid + "out=duplicate\n", valid + "skip=true\n", "root=\nout=sample\n", "root=sample\n")) {
            Files.writeString(config, invalid);
            Assert.expectThrows(Exception.class, () -> ProjectReviewInputs.options(config));
        }
        Files.writeString(config, valid);
        Assert.assertEquals(ProjectReviewInputs.options(config).size(), 2);
    }

    private void write(String relative, String content) throws Exception {
        Path target = root.resolve(relative);
        Files.createDirectories(target.getParent());
        Files.writeString(target, content);
    }
}
