package com.andrejzhurba.aqa.privat24;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesRegex;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThan;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * REST Assured examples against PrivatBank's public, unauthenticated
 * JSON endpoint (the same one privatbank.ua uses for its rates widget).
 *
 * <p>Demonstrates: request/response assertions, JSON-path extraction,
 * schema-shape validation and a negative lookup — no credentials involved.</p>
 */
public class PrivatBankPublicApiTest {

    private static final String RATES_PATH = "/pb/ajax/bank-metall-courses";

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = "https://privatbank.ua";
        RestAssured.useRelaxedHTTPSValidation();
    }

    @Test
    public void publicMetalRatesEndpointReturnsOkWithJsonBody() {
        given()
                .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) portfolio-check")
        .when()
                .get(RATES_PATH)
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo(true))
                .body("metalRates", not(emptyOrNullString()));
    }

    @Test
    public void goldBlockCarriesAValidRateDate() {
        given()
                .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) portfolio-check")
        .when()
                .get(RATES_PATH)
        .then()
                .statusCode(200)
                .body("metalRates.gold.date", matchesRegex("\\d{2}\\.\\d{2}\\.\\d{4}"));
    }

    @Test
    public void publishedGoldPricesAreParseableAndSpreadIsSane() {
        Response response = given()
                .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) portfolio-check")
        .when()
                .get(RATES_PATH);

        String purchase = response.jsonPath()
                .getString("metalRates.gold.rates.one.'1'.prices.purchaseRate");
        if (purchase == null) {
            // On weekends/holidays the bank publishes only the rate date.
            assertNotNull(response.jsonPath().getString("metalRates.gold.date"),
                    "When prices are absent, the rate date must still be present");
            return;
        }
        String sale = response.jsonPath()
                .getString("metalRates.gold.rates.one.'1'.prices.saleRate");
        // Prices arrive with a thousands separator: "6 435.00".
        assertTrue(purchase.matches("\\d[\\d\\s]*\\.\\d{2}"),
                "Unexpected purchase price format: " + purchase);
        assertTrue(sale.matches("\\d[\\d\\s]*\\.\\d{2}"),
                "Unexpected sale price format: " + sale);
        double buy = parsePrice(purchase);
        double sell = parsePrice(sale);
        assertTrue(sell >= buy,
                "Bank sells gold at " + sell + " but buys at " + buy + " — spread inverted");
    }

    @Test
    public void unknownAjaxEndpointReturnsNotFound() {
        given()
                .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) portfolio-check")
        .when()
                .get("/pb/ajax/this-endpoint-does-not-exist")
        .then()
                .statusCode(greaterThan(300));
    }

    /** Prices arrive with a thousands separator ("6 435.00"); strip any whitespace variant. */
    private double parsePrice(String raw) {
        return Double.parseDouble(raw.replaceAll("\\s", ""));
    }
}
