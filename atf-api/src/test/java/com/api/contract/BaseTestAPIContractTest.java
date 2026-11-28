package com.api.contract;

import com.api.BaseTestAPI;
import com.api.client.ApiClient;
import com.api.utils.ApiSleeper;
import com.api.validation.model.ApiErrorMessage;
import com.api.validation.model.ApiValidationError;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractSteps;
import com.support.contract.ids.AtfRuntimeConfigSandbox;
import com.support.contract.ids.AtfSourcePaths;
import com.support.config.UiRuntimeOptions;
import com.reporting.listener.TestListener;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.io.IOException;
import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.BASE_API_RUNTIME)
@AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_RUNTIME_CLASS)
@Listeners(TestListener.class)
public class BaseTestAPIContractTest {

    private static final String AUTH_TOKEN = "auth.token";
    private static final Path MAIN_API_ROOT = AtfSourcePaths.MAIN_API_ROOT;
    private static final Path API_CORE_ROOT = MAIN_API_ROOT;
    private static final Path API_CORE_CLIENT_ROOT = API_CORE_ROOT.resolve("client");
    private static final Path API_CORE_VALIDATION_ROOT = API_CORE_ROOT.resolve("validation");
    private static final Path API_CORE_VALIDATION_MODEL_ROOT = API_CORE_VALIDATION_ROOT.resolve("model");
    private static final Path API_CORE_UTILS_ROOT = API_CORE_ROOT.resolve("utils");
    private static final Path API_SUPPORT_ROOT = AtfSourcePaths.supportJavaPackage("com.api.support");
    private static final String API_CORE_VALIDATION_MODEL_PACKAGE =
            AtfSourcePaths.API_CORE_PACKAGE + ".validation.model";
    private static final List<String> LEGACY_API_ROOT_PACKAGES = List.of(
            "factory",
            "model",
            "service",
            "steps",
            "support"
    );
    private static final List<String> ILLEGAL_SUPPORT_GENERIC_PACKAGES = List.of(
            "client",
            "utils",
            "validation"
    );
    private static final List<String> UI_RUNTIME_MARKERS = List.of(
            "UIEngine",
            "UIEngineFactory",
            "DriverManager",
            "BaseTestUI",
            UiRuntimeOptions.UI_ENGINE_KEY,
            UiRuntimeOptions.UI_HEADLESS_KEY
    );

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_LISTENER_SETUP)
    public void baseTestApiWiresListenersAndClassScopedSetup() throws Exception {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "baseTestApiWiresListenersAndClassScopedSetup"
        );
        AtfContractSteps.expected(contract);

        Listeners listeners = BaseTestAPI.class.getAnnotation(Listeners.class);
        Assert.assertNotNull(listeners, "BaseTestAPI must declare TestNG listeners");
        Assert.assertEquals(Arrays.asList(listeners.value()), List.of(TestListener.class));
        Assert.assertTrue(Arrays.asList(listeners.value()).contains(TestListener.class));

        Method baseSetup = BaseTestAPI.class.getDeclaredMethod("baseSetup");
        BeforeClass beforeClass = baseSetup.getAnnotation(BeforeClass.class);
        Assert.assertNotNull(beforeClass, "baseSetup must be @BeforeClass");
        Assert.assertTrue(beforeClass.alwaysRun(), "baseSetup must always run");

        AtfContractSteps.observed("@Listeners contains the Core TestListener facade; Extent is reached through the facade | baseSetup=@BeforeClass(alwaysRun=true)");
        AtfContractSteps.verdict(
                "API tests inherit reporting and runtime readiness from one deterministic base hook.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_AUTH_READINESS)
    public void baseTestApiRequiresTokenForWriteFlowsWithoutHiddenSideEffects() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "baseTestApiRequiresTokenForWriteFlowsWithoutHiddenSideEffects"
        );
        AtfContractSteps.expected(contract);

        ExposedBaseTestAPI base = new ExposedBaseTestAPI();
        String callerBaseUri = io.restassured.RestAssured.baseURI;
        try (AtfRuntimeConfigSandbox ignored = AtfRuntimeConfigSandbox.open()) {
            io.restassured.RestAssured.baseURI = "https://caller.example.invalid";
            ignored.setSystemProperty("base.url.api", "https://first.example.invalid");
            ApiClient.init();
            Assert.assertEquals(io.restassured.RestAssured.baseURI, "https://caller.example.invalid",
                    "API initialization must preserve the consuming framework's REST Assured target.");
            io.restassured.specification.RequestSpecification first = ApiClient.requestWithoutAuth();
            ignored.setSystemProperty("base.url.api", "https://second.example.invalid");
            io.restassured.specification.RequestSpecification second = ApiClient.requestWithoutAuth();
            Assert.assertEquals(io.restassured.specification.SpecificationQuerier.query(first).getBaseUri(),
                    "https://first.example.invalid", "An existing request must retain its selected target.");
            Assert.assertEquals(io.restassured.specification.SpecificationQuerier.query(second).getBaseUri(),
                    "https://second.example.invalid", "A new request must read the current target without a reset hook.");
            ignored.setSystemProperty("base.url.api", " ");
            Assert.expectThrows(IllegalStateException.class, ApiClient::init);
            Assert.expectThrows(IllegalStateException.class, ApiClient::requestWithoutAuth);
            ignored.setSystemProperty("base.url.api", "https://second.example.invalid");
            ignored.setSystemProperty(AUTH_TOKEN, "token-for-contract");
            Assert.assertEquals(io.restassured.specification.SpecificationQuerier.query(ApiClient.request())
                    .getHeaders().getValue("Authorization"), "Bearer token-for-contract");
            Assert.assertEquals(io.restassured.RestAssured.baseURI, "https://caller.example.invalid",
                    "Request construction must not change the caller's target.");
            ignored.clearSystemProperty(AUTH_TOKEN);
            ignored.setConfig(AUTH_TOKEN, "");
            SkipException skip = Assert.expectThrows(SkipException.class, base::requireToken);
            Assert.assertTrue(skip.getMessage().contains("auth.token"));
            Assert.assertFalse(skip.getMessage().contains("GoRest"), "A reusable lifecycle must not name a sample product.");

            ignored.setConfig(AUTH_TOKEN, "token-for-contract");
            base.requireToken();
        } finally {
            io.restassured.RestAssured.baseURI = callerBaseUri;
        }

        AtfContractSteps.observed("request.targets=per-request | caller.baseURI=preserved | blank auth.token -> SkipException | non-blank auth.token -> write flow allowed");
        AtfContractSteps.verdict(
                "API write readiness is explicit and recoverable in reports.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_NO_UI_RUNTIME)
    public void apiCoreDoesNotInitializeUiEngineRuntime() throws IOException {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiCoreDoesNotInitializeUiEngineRuntime"
        );
        AtfContractSteps.expected(contract);

        List<Path> scannedRoots = List.of(
                AtfSourcePaths.MAIN_API_ROOT,
                AtfSourcePaths.TEST_JAVA_ROOT.resolve("com/api/tests"),
                API_SUPPORT_ROOT
        );
        for (Path root : scannedRoots) {
            Assert.assertTrue(Files.isDirectory(root), "The declared API source boundary must exist: " + root);
            try (Stream<Path> sources = javaFiles(root)) {
                Assert.assertTrue(sources.findAny().isPresent(), "An empty source boundary cannot prove API isolation: " + root);
            }
        }
        List<String> violations = scannedRoots.stream()
                .flatMap(BaseTestAPIContractTest::javaFiles)
                .flatMap(BaseTestAPIContractTest::uiRuntimeViolations)
                .collect(Collectors.toList());

        Assert.assertTrue(violations.isEmpty(), "API core must not reference UI runtime: " + violations);

        AtfContractSteps.observed("scanned.roots=" + scannedRoots + " | forbidden.markers=" + UI_RUNTIME_MARKERS);
        AtfContractSteps.verdict(
                "API core remains HTTP/API-only and does not initialize UI engine runtime.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_PACKAGE_ARCHITECTURE)
    public void apiMainPackagesSeparateRuntimeFoundationFromTestSupport() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiMainPackagesSeparateRuntimeFoundationFromTestSupport"
        );
        AtfContractSteps.expected(contract);

        List<Path> legacyPaths = LEGACY_API_ROOT_PACKAGES.stream()
                .map(MAIN_API_ROOT::resolve)
                .filter(Files::exists)
                .collect(Collectors.toList());
        List<Path> genericSupportPaths = ILLEGAL_SUPPORT_GENERIC_PACKAGES.stream()
                .map(API_SUPPORT_ROOT::resolve)
                .filter(Files::exists)
                .collect(Collectors.toList());

        Assert.assertTrue(Files.isDirectory(API_CORE_ROOT), "Missing API core root: " + API_CORE_ROOT);
        Assert.assertTrue(Files.isDirectory(API_CORE_CLIENT_ROOT), "Missing generic API client root: " + API_CORE_CLIENT_ROOT);
        Assert.assertTrue(Files.isDirectory(API_CORE_VALIDATION_ROOT), "Missing generic API validation root: " + API_CORE_VALIDATION_ROOT);
        Assert.assertTrue(Files.isDirectory(API_CORE_UTILS_ROOT), "Missing generic API utils root: " + API_CORE_UTILS_ROOT);
        Assert.assertTrue(Files.isDirectory(API_SUPPORT_ROOT), "Missing API support root: " + API_SUPPORT_ROOT);
        Assert.assertTrue(
                legacyPaths.isEmpty(),
                "Product-specific API support must stay in atf-tests under com.api.support: " + legacyPaths
        );
        Assert.assertTrue(
                genericSupportPaths.isEmpty(),
                "Generic reusable API packages belong to atf-api under com.api, not product support: " + genericSupportPaths
        );

        AtfContractSteps.observed("core.root=" + API_CORE_ROOT
                + " | core.client.root=" + API_CORE_CLIENT_ROOT
                + " | core.validation.root=" + API_CORE_VALIDATION_ROOT
                + " | core.utils.root=" + API_CORE_UTILS_ROOT
                + " | support.root=" + API_SUPPORT_ROOT
                + " | legacy.paths=" + legacyPaths
                + " | generic.support.paths=" + genericSupportPaths);
        AtfContractSteps.verdict(
                "API package ownership is explicit: generic HTTP framework pieces stay core, current domain flows stay support.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_CONSOLE_HYGIENE)
    public void apiCoreDoesNotWriteDirectlyToSystemOut() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiCoreDoesNotWriteDirectlyToSystemOut"
        );
        AtfContractSteps.expected(contract);

        List<String> violations = javaFiles(API_CORE_ROOT)
                .filter(path -> sourceContains(path, "System.out"))
                .map(Path::toString)
                .sorted()
                .collect(Collectors.toList());

        Assert.assertTrue(violations.isEmpty(), "API core must not write directly to System.out: " + violations);

        AtfContractSteps.observed("com.api.system.out.violations=" + violations);
        AtfContractSteps.verdict(
                "API core diagnostics are routed through framework reporting utilities.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_WAIT_CENTRALIZATION)
    public void apiCoreCentralizesThreadSleepUsage() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiCoreCentralizesThreadSleepUsage"
        );
        AtfContractSteps.expected(contract);

        List<String> violations = javaFiles(API_CORE_ROOT)
                .filter(path -> !path.endsWith("ApiSleeper.java"))
                .filter(path -> sourceContains(path, "Thread.sleep"))
                .map(Path::toString)
                .sorted()
                .collect(Collectors.toList());

        Assert.assertTrue(violations.isEmpty(), "API core waits must use ApiSleeper: " + violations);

        AtfContractSteps.observed("com.api.direct.thread.sleep.violations=" + violations);
        AtfContractSteps.verdict(
                "API core waits now share one interrupt policy.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_WAIT_INTERRUPT_POLICY)
    public void apiSleeperPreservesWaitPolicy() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiSleeperPreservesWaitPolicy"
        );
        AtfContractSteps.expected(contract);
        assertPollingContracts();

        Assert.expectThrows(
                IllegalArgumentException.class,
                () -> ApiSleeper.sleep(Duration.ofMillis(-1), "negative duration")
        );

        try {
            Thread.currentThread().interrupt();
            Assert.expectThrows(
                    IllegalStateException.class,
                    () -> ApiSleeper.sleep(Duration.ZERO, "interrupted api wait")
            );
            Assert.assertTrue(Thread.currentThread().isInterrupted(), "ApiSleeper must restore interrupted status");
        } finally {
            Thread.interrupted();
        }

        AtfContractSteps.observed("negative.duration=rejected | interrupted.status=preserved");
        AtfContractSteps.verdict(
                "API wait behavior is explicit, reusable, and test-covered.",
                contract.repairHint()
        );
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_VALIDATION_MODEL_BOUNDARY)
    public void apiCoreValidationModelsUseCorePackageNamespace() throws IOException {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "apiCoreValidationModelsUseCorePackageNamespace"
        );
        AtfContractSteps.expected(contract);

        Path errorModel = API_CORE_VALIDATION_MODEL_ROOT.resolve("ApiErrorMessage.java");
        Path validationModel = API_CORE_VALIDATION_MODEL_ROOT.resolve("ApiValidationError.java");
        Path responseValidator = API_CORE_VALIDATION_ROOT.resolve("ResponseValidator.java");

        Assert.assertEquals(declaredPackage(errorModel), API_CORE_VALIDATION_MODEL_PACKAGE);
        Assert.assertEquals(declaredPackage(validationModel), API_CORE_VALIDATION_MODEL_PACKAGE);
        Assert.assertEquals(ApiErrorMessage.class.getPackageName(), API_CORE_VALIDATION_MODEL_PACKAGE);
        Assert.assertEquals(ApiValidationError.class.getPackageName(), API_CORE_VALIDATION_MODEL_PACKAGE);
        Assert.assertFalse(
                Files.readString(responseValidator).contains("com.api.support.model.Api"),
                "ResponseValidator must not import generic validation DTOs from api.support.model"
        );

        AtfContractSteps.observed("validation.model.package=" + API_CORE_VALIDATION_MODEL_PACKAGE
                + " | errorModel=" + errorModel
                + " | validationModel=" + validationModel
                + " | responseValidator=" + responseValidator);
        AtfContractSteps.verdict(
                "API validation models are physically and logically owned by com.api.",
                contract.repairHint()
        );
    }

    private static void assertPollingContracts() {
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        java.util.function.Supplier<Integer> supplier = calls::incrementAndGet;
        try (AtfRuntimeConfigSandbox settings = AtfRuntimeConfigSandbox.open()
                .setSystemProperty("api.wait.timeout.seconds", "1")) {
            Assert.assertEquals(com.api.utils.WaitUtils.waitUntil(supplier, value -> value == 1, Duration.ofMillis(1)), Integer.valueOf(1));
            for (String invalid : List.of("-1", "0", "not-an-integer", "2147483648")) {
                settings.setSystemProperty("api.wait.timeout.seconds", invalid);
                calls.set(0);
                IllegalStateException failure = Assert.expectThrows(IllegalStateException.class,
                        () -> com.api.utils.WaitUtils.waitUntil(supplier, value -> true, Duration.ofMillis(1)));
                Assert.assertTrue(failure.getMessage().contains("api.wait.timeout.seconds"));
                Assert.assertEquals(calls.get(), 0, "Invalid current settings must fail before the supplier runs.");
            }
            settings.setSystemProperty("api.wait.timeout.seconds", "10");
            for (Duration invalid : List.of(Duration.ZERO, Duration.ofMillis(-1))) {
                calls.set(0);
                Assert.expectThrows(IllegalArgumentException.class,
                        () -> com.api.utils.WaitUtils.waitUntil(supplier, value -> true, invalid));
                Assert.assertEquals(calls.get(), 0, "Invalid polling intervals must not invoke callbacks.");
            }
            Assert.expectThrows(NullPointerException.class,
                    () -> com.api.utils.WaitUtils.waitUntil(supplier, value -> true, null));
            Assert.expectThrows(NullPointerException.class,
                    () -> com.api.utils.WaitUtils.waitUntil(null, value -> true, Duration.ofMillis(1)));
            calls.set(0);
            Assert.expectThrows(NullPointerException.class,
                    () -> com.api.utils.WaitUtils.waitUntil(supplier, null, Duration.ofMillis(1)));
            Assert.assertEquals(calls.get(), 0, "A missing condition must not invoke the supplier.");
            IllegalStateException original = new IllegalStateException("supplier failure");
            Assert.assertSame(Assert.expectThrows(IllegalStateException.class,
                    () -> com.api.utils.WaitUtils.waitUntil(() -> { throw original; }, value -> true, Duration.ofMillis(1))), original);
            java.util.concurrent.atomic.AtomicReference<Duration> observed = new java.util.concurrent.atomic.AtomicReference<>();
            try (org.mockito.MockedStatic<ApiSleeper> sleep = org.mockito.Mockito.mockStatic(ApiSleeper.class)) {
                sleep.when(() -> ApiSleeper.sleep(org.mockito.ArgumentMatchers.any(Duration.class), org.mockito.ArgumentMatchers.anyString()))
                        .thenAnswer(invocation -> { observed.set(invocation.getArgument(0)); throw original; });
                Assert.assertSame(Assert.expectThrows(IllegalStateException.class,
                        () -> com.api.utils.WaitUtils.waitUntil(() -> 1, value -> false, Duration.ofDays(1))), original);
                Assert.assertTrue(observed.get().compareTo(Duration.ofSeconds(10)) <= 0,
                        "A long poll interval must be capped by the remaining wait budget, without sleeping in this component test.");
            }
            settings.clearSystemProperty("api.wait.timeout.seconds").clearConfig("api.wait.timeout.seconds")
                    .setSystemProperty("explicit.wait.seconds", "1");
            Assert.assertEquals(com.api.utils.WaitUtils.waitUntil(() -> 7, value -> true, Duration.ofMillis(1)), Integer.valueOf(7));
            settings.setSystemProperty("explicit.wait.seconds", "invalid");
            Assert.expectThrows(IllegalStateException.class,
                    () -> com.api.utils.WaitUtils.waitUntil(supplier, value -> true, Duration.ofMillis(1)));
            settings.setSystemProperty("api.wait.timeout.seconds", "1");
            Assert.assertEquals(com.api.utils.WaitUtils.waitUntil(() -> 9, value -> true, Duration.ofMillis(1)), Integer.valueOf(9),
                    "An explicit API timeout takes precedence and invalid settings must not poison the class.");
        }
    }

    private static final class ExposedBaseTestAPI extends BaseTestAPI {
        private void requireToken() {
            requireTokenForWrites();
        }
    }

    private static Stream<Path> javaFiles(Path root) {
        try {
            if (!Files.exists(root)) {
                return Stream.empty();
            }
            return Files.walk(root)
                    .filter(Files::isRegularFile)
                    .filter(AtfSourcePaths::isJavaSource);
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading " + root, e);
        }
    }

    private static Stream<String> uiRuntimeViolations(Path file) {
        try {
            String source = Files.readString(file);
            return UI_RUNTIME_MARKERS.stream()
                    .filter(source::contains)
                    .map(marker -> file + " -> " + marker);
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading " + file, e);
        }
    }

    private static boolean sourceContains(Path file, String marker) {
        try {
            return Files.readString(file).contains(marker);
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading " + file, e);
        }
    }

    private static String declaredPackage(Path file) throws IOException {
        return Files.readAllLines(file).stream()
                .map(String::trim)
                .filter(line -> line.startsWith("package "))
                .findFirst()
                .map(line -> line.substring("package ".length(), line.length() - 1))
                .orElseThrow(() -> new AssertionError("Missing package declaration in " + file));
    }

}
