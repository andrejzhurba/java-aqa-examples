package com.andrejzhurba.aqa.privat24;

import com.andrejzhurba.aqa.ui.BaseUiTest;
import com.microsoft.playwright.Locator;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/**
 * Browser smoke suite for the public Privat24 web login page.
 *
 * <p>Scope deliberately stops at the auth boundary: the credential form is
 * captcha-protected on submit by design, so the suite verifies the page and
 * widget contract (structure, embedded OOPIF auth widget, phone masking,
 * consent gate, theme, rates, footer) and never submits credentials or
 * triggers SMS against a production banking system.</p>
 */
public class Privat24LoginUiTest extends BaseUiTest {

    private Privat24LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new Privat24LoginPage(page).open();
    }

    @Test
    public void loginPageOpensWithHeadingAndButton() {
        loginPage.expectOpen();
    }

    @Test
    public void authWidgetIsEmbeddedAsCrossOriginFrame() {
        // The frame attaches asynchronously; its content is OOPIF-scoped.
        page.waitForSelector("iframe[src*='login-widget.privat24.ua']",
                new com.microsoft.playwright.Page.WaitForSelectorOptions().setTimeout(20_000));
        assertTrue(page.locator("iframe[src*='login-widget.privat24.ua']").count() >= 1,
                "Expected the login-widget iframe to be attached to the login page");
    }

    @Test
    public void authWidgetExposesPhoneLoginForm() {
        loginPage.waitForWidgetForm();
        assertThat(loginPage.phoneInput()).isVisible();
        assertThat(loginPage.continueButton()).isVisible();
        assertThat(loginPage.consentNotice()).isVisible();
    }

    @Test
    public void phoneFieldMasksEnteredNumber() {
        loginPage.waitForWidgetForm();
        loginPage.phoneInput().fill("671234567");
        // Privat24 groups the digits in pairs: 67 123 45 67.
        assertEquals(loginPage.phoneInput().inputValue(), "67 123 45 67",
                "Phone field should auto-format the entered number");
    }

    @Test
    public void consentCheckboxIsInteractive() {
        loginPage.waitForWidgetForm();
        var input = loginPage.consentCheckbox().first();
        boolean initial = input.isChecked();
        loginPage.consentCheckboxControl().click(); // hidden input -> click the styled wrapper
        assertEquals(input.isChecked(), !initial, "Consent should toggle on click");
        loginPage.consentCheckboxControl().click();
        assertEquals(input.isChecked(), initial, "Consent should toggle back");
    }

    @Test
    public void themeToggleSwitchesBodyToDarkBackground() {
        loginPage.openLanding(); // footer toggle is unobstructed on the landing page
        String before = loginPage.bodyBackground();
        loginPage.themeToggle().click();
        String after = waitUntil(() -> {
            String bg = loginPage.bodyBackground();
            return bg.equals(before) ? null : bg;
        });
        assertNotEquals(after, before, "Theme toggle should change the body background");
        String[] parts = after.replaceAll("[^0-9, ]", "").split(",");
        int luminance = Integer.parseInt(parts[0].trim())
                + Integer.parseInt(parts[1].trim())
                + Integer.parseInt(parts[2].trim());
        assertTrue(luminance < 200, "Expected a dark background after toggling, got " + after);
    }

    @Test
    public void exchangeRateBlockShowsNumericUsdPair() {
        String text = loginPage.exchangeRateBlock().first().innerText();
        // The pair renders as two lines or "buy / sell" depending on viewport width.
        assertTrue(text.matches("(?s).*\\d+\\.\\d+\\D+\\d+\\.\\d+.*"),
                "Expected a numeric buy/sell pair like '44.75 / 45.24', got: " + text);
    }

    @Test
    public void footerLinksPointToOfficialPrivatDomains() {
        assertEquals(loginPage.footerLink("API").getAttribute("href"),
                "https://api.privatbank.ua/");
        assertTrue(loginPage.footerLink("Безпека").getAttribute("href")
                        .startsWith("https://privatbank.ua/"),
                "Security link should stay on the official domain");
        assertTrue(loginPage.footerLink("Регламент і тарифи").getAttribute("href")
                        .startsWith("https://privatbank.ua/"),
                "Tariffs link should stay on the official domain");
    }

    /** Polls until the supplier returns a non-null value or the timeout expires. */
    private String waitUntil(java.util.function.Supplier<String> probe) {
        long deadline = System.currentTimeMillis() + 10_000;
        String value;
        while (System.currentTimeMillis() < deadline) {
            value = probe.get();
            if (value != null) {
                return value;
            }
            page.waitForTimeout(200);
        }
        throw new AssertionError("Condition was not met within 10s");
    }
}
