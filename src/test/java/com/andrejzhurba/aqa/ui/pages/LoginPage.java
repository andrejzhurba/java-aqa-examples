package com.andrejzhurba.aqa.ui.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Page Object Model for https://the-internet.herokuapp.com/login —
 * locators and actions are private, the test API speaks business intent.
 */
public class LoginPage {

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public LoginPage open() {
        page.navigate("https://the-internet.herokuapp.com/login");
        return this;
    }

    public LoginPage loginAs(String username, String password) {
        page.locator("#username").fill(username);
        page.locator("#password").fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
        return this;
    }

    public String flashMessage() {
        return page.locator("#flash").innerText().trim();
    }

    public boolean isLoaded() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).isVisible();
    }
}
