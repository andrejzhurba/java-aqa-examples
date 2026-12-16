package com.andrejzhurba.aqa.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * REST API test examples (REST Assured + TestNG) against the public
 * api.restful-api.dev demo. Covers CRUD lifecycle, JSON-schema contract
 * validation and negative scenarios.
 */
public class ObjectApiTest {

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = "https://api.restful-api.dev";
        RestAssured.filters(new io.restassured.filter.log.RequestLoggingFilter(),
                            new io.restassured.filter.log.ResponseLoggingFilter());
    }

    @Test(priority = 1)
    public void createObjectReturnsIdAndEchoesPayload() {
        String payload = new ObjectPayloadBuilder()
                .name("QA Test Widget")
                .price(99)
                .stock(7)
                .toJson();

        given()
                .contentType(ContentType.JSON)
                .body(payload)
        .when()
                .post("/objects")
        .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("name", equalTo("QA Test Widget"))
                .body("data.price", equalTo(99))
                .body("data.stock", equalTo(7))
                .body("createdAt", notNullValue());
    }

    @Test(priority = 2)
    public void getObjectMatchesResponseSchema() {
        String id = createObject();

        given()
        .when()
                .get("/objects/" + id)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("object-schema.json"));
    }

    @Test(priority = 3)
    public void partialUpdateChangesOnlyRequestedField() {
        String id = createObject();

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Updated Name\"}")
        .when()
                .patch("/objects/" + id)
        .then()
                .statusCode(200)
                .body("name", equalTo("Updated Name"));

        given()
        .when()
                .get("/objects/" + id)
        .then()
                .statusCode(200)
                .body("name", equalTo("Updated Name"))
                .body("data.price", equalTo(10)); // untouched by PATCH
    }

    @Test(priority = 4)
    public void deleteObjectMakesItNotFound() {
        String id = createObject();

        given()
        .when()
                .delete("/objects/" + id)
        .then()
                .statusCode(200)
                .body("message", notNullValue());

        given()
        .when()
                .get("/objects/" + id)
        .then()
                .statusCode(404);
    }

    @Test(priority = 5)
    public void unknownIdIsNotFound() {
        given()
        .when()
                .get("/objects/00000000-0000-0000-0000-000000000000")
        .then()
                .statusCode(404);
    }

    private String createObject() {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(new ObjectPayloadBuilder().toJson())
        .when()
                .post("/objects");
        return response.then().statusCode(200).extract().path("id");
    }
}
