package com.ui.support.validation.contract;
import com.ui.support.model.RegistrationData;
import com.ui.support.pages.RegisterPage;
import org.testng.Assert;
import java.util.Map;

/** Product submission oracles; field values remain private to assertions, including passwords. */
public final class RegistrationSubmissionValidation {
    public void copiedIdentity(RegistrationData original, RegistrationData changed, String email, String password) {
            Assert.assertEquals(original.email(), email, "Changing a copy must preserve the original identity");
            Assert.assertEquals(original.postal(), "10001");
            Assert.assertEquals(changed.email(), "changed@example.com");
            Assert.assertEquals(changed.postal(), "20002");
            Assert.assertEquals(changed.firstName(), "John");
            Assert.assertEquals(changed.password(), password);
    }
    public void oneSubmission(int submissions, int sessionClears, String errorText, String email, String password, Map<String,String> values) {
        Assert.assertEquals(submissions, 1);
        Assert.assertEquals(sessionClears, 0);
        Assert.assertEquals(errorText, "Registration rejected");
        Assert.assertTrue(email.matches("user_[a-z0-9]{10}@example\\.com"),
                "Repair hint: generated shape is checked; global uniqueness is not established");
        Assert.assertTrue(password.matches("Aa1@[A-Za-z0-9]{8}"),
                "Repair hint: retain the required password categories and length without logging its value");
        java.util.Map<String, String> expected = new java.util.HashMap<>();
        expected.put(RegisterPage.FIRST_NAME, "John");
        expected.put(RegisterPage.LAST_NAME, "Doe");
        expected.put(RegisterPage.DOB, "1990-01-01");
        expected.put(RegisterPage.STREET, "Main Street 1");
        expected.put(RegisterPage.POSTAL, "10001");
        expected.put(RegisterPage.HOUSE_NUMBER, "5");
        expected.put(RegisterPage.CITY, "Bucharest");
        expected.put(RegisterPage.STATE, "B");
        expected.put(RegisterPage.COUNTRY, "RO");
        expected.put(RegisterPage.PHONE, "0712345678");
        expected.put(RegisterPage.EMAIL, email);
        expected.put(RegisterPage.PASSWORD, password);
        Assert.assertEquals(values.keySet(), expected.keySet(),
                "Repair hint: both factory routes must submit the complete maintained flat resource fixture");
        for (String selector : expected.keySet()) {
            Assert.assertTrue(java.util.Objects.equals(values.get(selector), expected.get(selector)),
                    "Repair hint: the submitted field differs from its expected value at " + selector);
        }
    }
}
