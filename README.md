# Java AQA Examples

[![CI](https://github.com/andrejzhurba/java-aqa-examples/actions/workflows/ci.yml/badge.svg)](https://github.com/andrejzhurba/java-aqa-examples/actions/workflows/ci.yml)

Compact, runnable automation examples in Java: REST API tests with **REST Assured** and web UI tests with **Playwright Java**, executed by **TestNG** on public demo applications.

## Stack

| Area | Tools |
|---|---|
| Language | Java 17 |
| Runner | TestNG (suite XML, data providers, parallel classes) |
| API testing | REST Assured (payload builders, JSON-schema validation, logging filters) |
| UI testing | Playwright (Chromium headless, role and id locators, auto-waiting) |
| Build | Maven |

## Structure

```
src/test/java/com/andrejzhurba/aqa/
├── api/
│   ├── ObjectApiTest.java         # REST Assured: CRUD lifecycle, schema check, negative cases
│   └── ObjectPayloadBuilder.java  # Builder pattern for request payloads
├── privat24/
│   ├── Privat24LoginPage.java     # Page Object for the Privat24 web login (incl. OOPIF widget)
│   ├── Privat24LoginUiTest.java   # Browser smoke: structure, auth widget, theme, rates, footer
│   └── PrivatBankPublicApiTest.java # REST Assured against PrivatBank's public rates endpoint
└── ui/
    ├── BaseUiTest.java            # Playwright lifecycle: browser per class, context per test
    ├── LoginTest.java             # DataProvider-driven positive/negative login scenarios
    └── pages/LoginPage.java       # Page Object Model example
src/test/resources/
├── object-schema.json             # JSON-schema contract for API response
├── testng.xml                     # default suite
└── testng-privat24.xml            # Privat24 web + public API suite
```

## Privat24 web suite

The `privat24/` package targets the live Privat24 web login (`next.privat24.ua`)
and PrivatBank's public rates endpoint — the same stack (Java 17, TestNG, REST
Assured, Playwright, Maven) applied to a real, hard production surface:

- **Cross-origin auth widget**: the credential form lives in a `login-widget.privat24.ua` OOPIF; Playwright's `FrameLocator` drives it transparently (phone masking, custom consent control).
- **Production-safe scope**: the suite verifies the page/widget contract and **never submits credentials or triggers SMS** — the submit path is captcha-gated by design, so a portfolio suite stops at that boundary instead of hammering a live bank.
- **Resilient locators over a churning UI**: CSS-module hashes (`close_xxx`, `switchCheckbox_183`) change per build, so locators match stable prefixes and role/text, not generated class names.
- **Holiday-aware API contract**: the metal-rates endpoint publishes only a rate date on weekends/holidays, so the test validates the envelope always and price format only when prices are present.

Run just this suite:

```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-privat24.xml
```

## Design notes

- **Isolation**: every UI test gets a fresh `BrowserContext` (clean cookies/storage), so tests never depend on each other's state; the browser itself launches once per class for speed.
- **Resilient locators**: role-based `getByRole` and stable `id` selectors instead of brittle CSS/XPath chains.
- **No sleeps**: Playwright auto-waiting + explicit assertions only.
- **Contract testing**: API responses validated against a JSON schema, not just field-by-field equals.
- **Negative coverage**: deleted and unknown resources must answer 404; PATCH must not touch unrelated fields.

## Run

```bash
# one-time browser install
mvn org.codehaus.mojo:exec-maven-plugin:3.1.1:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

mvn test
```

Target apps are public demos ([api.restful-api.dev](https://api.restful-api.dev), [the-internet](https://the-internet.herokuapp.com)); occasional upstream flakiness is possible.
