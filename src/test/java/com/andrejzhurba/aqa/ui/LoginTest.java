package com.andrejzhurba.aqa.ui;

import com.andrejzhurba.aqa.ui.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * UI test examples (Playwright Java + TestNG) on the-internet demo app.
 * Uses role and id locators (resilient to CSS churn) and
 * auto-waiting assertions instead of sleeps.
 */
public class LoginTest extends BaseUiTest {

    @Test
    public void validCredentialsShowSecurePage() {
        new LoginPage(page)
                .open()
                .loginAs("tomsmith", "SuperSecretPassword!");

        assertTrue(page.url().contains("/secure"),
                "Expected redirect to /secure, was: " + page.url());
        assertTrue(new LoginPage(page).flashMessage().contains("You logged into a secure area!"));
    }

    @Test(dataProvider = "badCredentials")
    public void invalidCredentialsAreRejected(String user, String pass, String expectedError) {
        new LoginPage(page)
                .open()
                .loginAs(user, pass);

        assertTrue(new LoginPage(page).flashMessage().contains(expectedError));
        assertTrue(page.url().contains("/login"), "Should stay on the login page");
    }

    @DataProvider(name = "badCredentials")
    public Object[][] badCredentials() {
        return new Object[][]{
                {"tomsmith", "wrong", "Your password is invalid!"},
                {"notuser", "SuperSecretPassword!", "Your username is invalid!"},
                {"", "", "Your username is invalid!"}
        };
    }
}
