package com.atf.governance;

import atf.core.json.JsonDocuments;
import atf.governance.LibraryIdentity;
import atf.governance.evidence.OwnedProcesses;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.publication.PublishedLibrary;
import com.fasterxml.jackson.databind.JsonNode;
import com.atf.governance.documentation.living.DocumentationGovernanceFixtures;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Native admission binds shared algorithms to physical binaries and retained project acceptance. */
public class SharedGovernanceAdoptionTest {
    @Test
    public void loadedPublicationsMatchPhysicalProvenance() throws Exception {
        Path root = GovernanceFiles.root();
        JsonNode metadata = JsonDocuments.read(Files.readString(root.resolve("lib/library-provenance.json")));
        JsonNode record = metadata.required("governanceLibrary");
        Assert.assertEquals(record.required("policySchema").intValue(), 1);
        var inputs = new ArrayList<PublishedLibrary.SourceInput>();
        for (JsonNode input : record.required("producerInputFiles")) inputs.add(new PublishedLibrary.SourceInput(
                text(input, "path"), text(input, "sha256")));
        JsonNode proof = record.required("nativeQualification");
        for (String suite : List.of("jvm.JavaSourceContextTest", "jvm.JavaLexicalFactsTest",
                "documentation.links.MarkdownLinkSyntaxTest", "evidence.EvidenceChecksTest")) {
            String qualifiedSuite = "atf.governance." + suite;
            String source = "src/test/java/" + qualifiedSuite.replace('.', '/') + ".java";
            Assert.assertTrue(record.required("producerInputFiles").findValuesAsText("path").contains(source),
                    "The producer input seal must include " + source);
            Assert.assertTrue(java.util.stream.StreamSupport.stream(proof.required("reportFiles").spliterator(), false)
                            .anyMatch(report -> report.asText().equals("TEST-" + qualifiedSuite + ".xml")),
                    "The producer qualification must include the original result for " + suite);
        }
        Assert.assertTrue(java.util.stream.StreamSupport.stream(proof.required("caseIdentities").spliterator(), false)
                        .anyMatch(test -> test.asText().equals("atf.governance.evidence.EvidenceChecksTest#aNativeTimeoutStopsItsOwnedTreeAndPreservesRedirectedStdout")),
                "The qualified J0 release must prove native timeout cleanup and retained stdout.");
        var descriptor = new PublishedLibrary.Descriptor(text(record, "coordinate"), text(record, "jar"), text(record, "pom"),
                text(record, "jarSha256"), text(record, "pomSha256"), bool(record, "sourceIncluded"),
                text(record, "producerSourceInputsSha256"), inputs, new PublishedLibrary.Qualification(integer(proof, "tests"),
                integer(proof, "failures"), integer(proof, "errors"), integer(proof, "skipped")));
        String version = GovernanceFiles.text(GovernanceFiles.child(GovernanceFiles.pom(root.resolve("pom.xml")), "properties"),
                "atf.governancekit.version", "");
        Assert.assertTrue(version.matches("[A-Za-z0-9_.-]+"), "The parent declares the exact managed Governance Kit version");
        Assert.assertEquals(descriptor.coordinate(), "atf.api:atf-governance-kit:" + version);
        PublishedLibrary.verify(root, descriptor, LibraryIdentity.loaded(OwnedProcesses.class));
        JsonNode core = metadata.required("coreLibrary");
        Assert.assertEquals(record.required("dependencies").get(0), core,
                "The reference reader and the audit classpath must identify the same Core publication.");
        Assert.assertEquals(text(core, "coordinate"), "atf.api:atf-core:1.0.0-c6");
        PublishedLibrary.verifyPair(root, new PublishedLibrary.Pair(text(core, "coordinate"), text(core, "jar"), text(core, "pom"),
                text(core, "jarSha256"), text(core, "pomSha256")), LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class));
        Assert.assertTrue(FrameworkArchitectureRules.validateSharedGovernance(root).isEmpty(),
                "The actual project must execute the same shared ownership guard as controlled mutations.");
    }

    @Test
    public void renamedCopiedEnginesFailAndTheSharedGuardAcceptsRepair() throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            String file = "atf-governance/src/main/java/renamed/Copy.java";
            fixture.write(file, "package renamed; class DocumentationStyleRules {}");
            Assert.assertTrue(FrameworkArchitectureRules.validateSharedGovernance(fixture.root).stream()
                    .anyMatch(item -> item.contains("SHARED-GOVERNANCE")), "A renamed package cannot legitimize a copied engine.");
            fixture.write(file, "package renamed; class ProjectAcceptancePolicy {}");
            Assert.assertTrue(FrameworkArchitectureRules.validateSharedGovernance(fixture.root).isEmpty());
            String launcher = "atf-governance/src/main/java/com/atf/governance/QualityAudit.java";
            fixture.write(launcher, "package com.atf.governance; class QualityAudit { void launch() {} }");
            Assert.assertTrue(FrameworkArchitectureRules.validateSharedGovernance(fixture.root).stream()
                    .anyMatch(item -> item.contains("QualityAudit")), "A locally implemented launcher must not pass as shared delegation.");
            fixture.write(launcher, "package com.atf.governance; class QualityAudit { void launch() { atf.governance.maven.MavenAuditBootstrap.prepare(null, null, null, null, null); } }");
            Assert.assertTrue(FrameworkArchitectureRules.validateSharedGovernance(fixture.root).isEmpty());
        }
    }

    @Test
    public void applicationTargetsStayElevenAndGovernanceOwnsTheSharedDependency() throws Exception {
        try (GovernanceFiles.Fixture fixture = DocumentationGovernanceFixtures.documentation()) {
            String file = "atf-api/pom.xml";
            String original = Files.readString(fixture.root.resolve(file));
            String wrongTarget = original.contains("</properties>")
                    ? original.replace("</properties>", "<maven.compiler.release>21</maven.compiler.release></properties>")
                    : original.replace("</project>", "<properties><maven.compiler.release>21</maven.compiler.release></properties></project>");
            fixture.write(file, wrongTarget);
            Assert.assertTrue(FrameworkArchitectureRules.validate(fixture.root).stream()
                    .anyMatch(item -> item.startsWith(file + ": ") && item.contains("SDK-OWNERSHIP application modules target Java 11")));
            fixture.write(file, original);
            Assert.assertFalse(FrameworkArchitectureRules.validate(fixture.root).stream()
                    .anyMatch(item -> item.contains("application modules target Java 11")));
            fixture.write(file, original.replace("</project>", "<dependencies><dependency><groupId>atf.api</groupId><artifactId>atf-governance-kit</artifactId>"
                    + "<version>${atf.governancekit.version}</version></dependency></dependencies></project>"));
            Assert.assertTrue(FrameworkArchitectureRules.validate(fixture.root).stream()
                    .anyMatch(item -> item.contains("the common governance library belongs only to atf-governance")));
            fixture.write(file, original);
            Assert.assertFalse(FrameworkArchitectureRules.validate(fixture.root).stream()
                    .anyMatch(item -> item.contains("the common governance library belongs only to atf-governance")));
        }
    }

    @Test
    public void actualAuditRunnerRejectsASubstitutedSharedArchiveAndAcceptsItsRepair() throws Exception {
        Path project = GovernanceFiles.root();
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            fixture.write("pom.xml", Files.readString(project.resolve("pom.xml")));
            fixture.write("atf-governance/pom.xml", Files.readString(project.resolve("atf-governance/pom.xml")));
            Path kit = LibraryIdentity.loaded(JavaSourceContext.class).location();
            Path core = LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class).location();
            for (Path binary : List.of(kit, core)) {
                String name = binary.getFileName().toString();
                Files.createDirectories(fixture.root.resolve("lib"));
                Files.copy(binary, fixture.root.resolve("lib").resolve(name));
                String pom = name.replaceFirst("\\.jar$", ".pom");
                Files.copy(project.resolve("lib").resolve(pom), fixture.root.resolve("lib").resolve(pom));
            }
            Assert.assertEquals(QualityAudit.libraryBindings(fixture.root).size(), 4);
            Path substituted = fixture.root.resolve("lib").resolve(kit.getFileName());
            Files.write(substituted, new byte[] {1}, java.nio.file.StandardOpenOption.APPEND);
            IOException failure = Assert.expectThrows(IOException.class, () -> QualityAudit.libraryBindings(fixture.root));
            Assert.assertTrue(failure.getMessage().contains("QUALITY-RUNNER-DRIFT"));
            Assert.assertTrue(failure.getMessage().contains("Repair hint:"));
            Files.copy(kit, substituted, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Assert.assertEquals(QualityAudit.libraryBindings(fixture.root).size(), 4);
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.required(field);
        Assert.assertTrue(value.isTextual() && !value.textValue().isBlank(), "Explicit textual publication field: " + field);
        return value.textValue();
    }

    private static boolean bool(JsonNode node, String field) {
        JsonNode value = node.required(field);
        Assert.assertTrue(value.isBoolean(), "Explicit boolean publication field: " + field);
        return value.booleanValue();
    }

    private static int integer(JsonNode node, String field) {
        JsonNode value = node.required(field);
        Assert.assertTrue(value.isIntegralNumber() && value.canConvertToInt(), "Explicit integer publication field: " + field);
        return value.intValue();
    }
}
