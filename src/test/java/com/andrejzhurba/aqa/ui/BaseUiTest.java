package com.andrejzhurba.aqa.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * Playwright lifecycle: one browser per test class (expensive),
 * one isolated context per test (fresh cookies/storage, no test coupling).
 */
public abstract class BaseUiTest {

    protected Playwright playwright;
    protected Browser browser;
    protected Page page;

    @BeforeClass
    public void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true));
    }

    @BeforeMethod
    public void createContext() {
        page = browser.newPage();
        page.setDefaultTimeout(30_000);
    }

    @AfterMethod
    public void closeContext() {
        page.close();
    }

    @AfterClass
    public void closeBrowser() {
        browser.close();
        playwright.close();
    }
}
