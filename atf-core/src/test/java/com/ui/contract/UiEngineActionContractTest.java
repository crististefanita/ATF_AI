package com.ui.contract;

import com.reporting.listener.TestListener;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.ids.AtfContractSteps;
import com.support.contract.yaml.AtfCoreYamlContractCatalog;
import com.support.contract.yaml.model.AtfCoreYamlUiEngineSpec;
import com.ui.contract.support.UiActionAuditFixture;
import com.ui.contract.support.UiActionAuditAssertions;
import com.ui.contract.support.UiActionInputCase;
import com.ui.engine.UIEngine;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_ACTION_PARITY)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_CLASS)
@Listeners(TestListener.class)
public class UiEngineActionContractTest {
    private UiActionAuditFixture fixture;

    @BeforeMethod(alwaysRun = true)
    public void prepareActionContext() { fixture = new UiActionAuditFixture(); }

    @AfterMethod(alwaysRun = true)
    public void releaseActionContext() {
        UiActionAuditFixture owned = fixture;
        fixture = null;
        if (owned != null) owned.close();
    }

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_INTERFACE_SURFACE)
    public void uiEngineInterfaceExposesCanonicalActionSurface() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "uiEngineInterfaceExposesCanonicalActionSurface"
        );
        AtfContractSteps.expected(contract);

        List<String> actualMethods = methodNames(UIEngine.class);
        List<String> requiredActions = requiredActions();
        List<String> missing = requiredActions.stream()
                .filter(action -> !actualMethods.contains(action))
                .collect(Collectors.toList());

        AtfContractSteps.observed("required.actions=" + requiredActions
                + " | interface.methods=" + actualMethods
                + " | missing=" + missing);

        Assert.assertTrue(missing.isEmpty(), "UIEngine missing required actions: " + missing);
        AtfContractSteps.verdict(
                "UIEngine remains the single canonical action surface.",
                contract.repairHint()
        );
    }

    private static List<String> methodNames(Class<?> type) {
        return List.of(type.getMethods()).stream()
                .map(Method::getName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }


    @DataProvider(name = "auditedInputValues")
    public Object[][] auditedInputValues() {
        Object[][] inputs = {
                {"password-label", "#entry", "Password", "TEXT", true},
                {"password-locator", "input[data-test='password']", "Entry", "TEXT", true},
                {"password-type", "input[type='password']", "Entry", "TEXT", true},
                {"secret-label", "#entry", "Client secret", "TEXT", true},
                {"token-camel-case", "#apiToken", "Entry", "TEXT", true},
                {"pin-label", "#entry", "PIN code", "TEXT", true},
                {"password-empty", "#password", "Password", "EMPTY", true},
                {"password-null", "#password", "Password", "NULL", true},
                {"ordinary-text", "#email", "Email address", "TEXT", false},
                {"ordinary-empty", "#email", "Email address", "EMPTY", false},
                {"ordinary-null", "#email", "Email address", "NULL", false},
                {"bounded-password-token", "#passwordlessChoice", "Passwordless option", "TEXT", false},
                {"bounded-pin-token", "#spinner", "Spinner count", "TEXT", false}
        };
        List<Object[]> cases = new ArrayList<>();
        for (Object[] input : inputs) {
            for (boolean autoWait : List.of(false, true)) {
                cases.add(new Object[]{input[0], input[1], input[2], input[3], input[4], autoWait});
            }
        }
        return cases.toArray(new Object[0][]);
    }


    @Test(dataProvider = "auditedInputValues")
    public void typedInputKeepsEngineValuesAndAuditableRedactedDetails(
            String caseId, String selector, String description, String valueKind,
            boolean sensitive, boolean autoWait) {
        UiActionInputCase input = new UiActionInputCase(caseId, selector, description, valueKind, sensitive, autoWait);
        fixture.givenInput(input.autoWait, null);
        fixture.type(input.selector, input.description, input.value);
        fixture.validate(() -> UiActionAuditAssertions.acceptedInput(fixture, input));
    }

    @Test
    public void redactedInputKeepsOriginalEngineFailureAndSingleFailedVerdict() {
        for (boolean autoWait : List.of(false, true)) {
            RuntimeException failure = new IllegalStateException("Synthetic provider failure");
            fixture.givenInput(autoWait, failure);
            AssertionError observed = Assert.expectThrows(AssertionError.class,
                    () -> fixture.type("#password", "Password", "audit-failure-sentinel"));
            fixture.validate(() -> UiActionAuditAssertions.rejectedInput(fixture, observed, failure));
        }
        fixture.finishExpectedRejection();
    }

    private static List<String> requiredActions() {
        return AtfCoreYamlContractCatalog.uiEngineContracts().stream()
                .filter(spec -> "required-action".equals(spec.kind()))
                .map(AtfCoreYamlUiEngineSpec::value)
                .collect(Collectors.toUnmodifiableList());
    }
}
