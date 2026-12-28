package com.andrejzhurba.aqa.privat24;

import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Page Object for the public Privat24 web login page (next.privat24.ua/login).
 *
 * <p>The credential form lives in a cross-origin iframe
 * ({@code login-widget.privat24.ua}) protected by AWS WAF captcha on submit,
 * so the object exposes the frame via {@link FrameLocator} and stops at the
 * form boundary: a portfolio suite must never submit real credentials or
 * trigger SMS flows against a production banking system.</p>
 */
public class Privat24LoginPage {

    public static final String URL = "https://next.privat24.ua/login";
    public static final String LANDING_URL = "https://next.privat24.ua/";
    private static final Pattern NUMERIC_RATE = Pattern.compile("\\d+\\.\\d+\\s*/\\s*\\d+\\.\\d+");

    private final Page page;

    public Privat24LoginPage(Page page) {
        this.page = page;
    }

    public Privat24LoginPage open() {
        page.navigate(URL);
        dismissCookieBannerIfPresent();
        return this;
    }

    /** Cookie consent is a one-time banner; tests must not depend on its state. */
    public void dismissCookieBannerIfPresent() {
        Locator agree = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Погодитися"));
        if (agree.count() > 0 && agree.first().isVisible()) {
            agree.first().click();
        }
    }

    public Locator heading() {
        return page.getByText("Вхід до Приват24");
    }

    public Locator loginButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Увійти"));
    }

    /**
     * The theme switch is a hidden checkbox behind a styled control (the id
     * carries a build-time suffix, so match the stable prefix). The styled
     * wrapper is the clickable part; it is the input's parent element.
     */
    public Locator themeToggle() {
        return page.locator("input[type='checkbox'][id^='switchCheckbox']").locator("xpath=..");
    }

    /** Open the marketing landing page (no login-widget overlay over the footer). */
    public Privat24LoginPage openLanding() {
        page.navigate(LANDING_URL);
        dismissCookieBannerIfPresent();
        return this;
    }

    /** Cross-origin auth widget; Playwright routes through the OOPIF transparently. */
    public FrameLocator loginWidget() {
        return page.frameLocator("iframe[src*='login-widget.privat24.ua']");
    }

    public Locator phoneInput() {
        return loginWidget().locator("input[type='tel']");
    }

    /** The widget iframe attaches and renders asynchronously after page load. */
    public Privat24LoginPage waitForWidgetForm() {
        page.waitForSelector("iframe[src*='login-widget.privat24.ua']",
                new Page.WaitForSelectorOptions().setTimeout(20_000));
        phoneInput().waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        return this;
    }

    /** Hidden checkbox + custom styled wrapper (the parent is the clickable part). */
    public Locator consentCheckbox() {
        return loginWidget().locator("input[type='checkbox']");
    }

    public Locator consentCheckboxControl() {
        return consentCheckbox().first().locator("xpath=..");
    }

    public Locator consentNotice() {
        // The link text is inflected (instrumental case), match the stable tail.
        return loginWidget().getByText("обробку персональних даних");
    }

    public Locator continueButton() {
        return loginWidget().getByRole(AriaRole.BUTTON,
                new FrameLocator.GetByRoleOptions().setName("Продовжити"));
    }

    /** CSS-module class (close_xxx) — match the stable prefix, not the hash. */
    public void closeWidget() {
        Locator close = loginWidget().locator("[class^='close_']");
        close.first().waitFor(new Locator.WaitForOptions().setTimeout(10_000));
        close.first().click();
        phoneInput().waitFor(new Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN).setTimeout(10_000));
    }

    public Locator exchangeRateBlock() {
        return page.locator("a", new Page.LocatorOptions().setHasText(NUMERIC_RATE));
    }

    public Locator footerLink(String name) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(name));
    }

    public String bodyBackground() {
        return (String) page.evaluate("getComputedStyle(document.body).backgroundColor");
    }

    public void expectOpen() {
        assertThat(heading()).isVisible();
        assertThat(loginButton()).isVisible();
    }
}
