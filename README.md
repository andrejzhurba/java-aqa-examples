# Java AQA Examples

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
└── ui/
    ├── BaseUiTest.java            # Playwright lifecycle: browser per class, context per test
    ├── LoginTest.java             # DataProvider-driven positive/negative login scenarios
    └── pages/LoginPage.java       # Page Object Model example
src/test/resources/
├── object-schema.json             # JSON-schema contract for API response
└── testng.xml                     # suite definition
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
mvn com.microsoft.playwright:playwright:1.49.0:run -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

mvn test
```

Target apps are public demos ([api.restful-api.dev](https://api.restful-api.dev), [the-internet](https://the-internet.herokuapp.com)); occasional upstream flakiness is possible.
