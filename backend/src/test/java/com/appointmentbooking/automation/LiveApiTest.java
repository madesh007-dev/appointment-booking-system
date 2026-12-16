package com.appointmentbooking.automation;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import io.restassured.RestAssured;

class LiveApiTest {

    private static final String BASE_URL = "http://localhost:8080";

    @BeforeAll
    static void configure() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    @EnabledIfSystemProperty(named = "api.tests.enabled", matches = "true")
    void publicServicesEndpointReturnsActiveServices() {
        given()
            .when()
            .get("/api/services")
            .then()
            .statusCode(200)
            .body("size()", equalTo(3))
            .body("active", everyItem(equalTo(true)))
            .body("id", everyItem(notNullValue()));
    }

    @Test
    @EnabledIfSystemProperty(named = "api.tests.enabled", matches = "true")
    void invalidRegistrationIsRejected() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "fullName": "",
                  "email": "invalid",
                  "password": "short"
                }
                """)
            .when()
            .post("/api/auth/register")
            .then()
            .statusCode(400);
    }

    @Test
    @EnabledIfSystemProperty(named = "api.tests.enabled", matches = "true")
    void unauthorizedAppointmentAccessIsRejected() {
        given()
            .when()
            .get("/api/appointments")
            .then()
            .statusCode(401);
    }

    @Test
    @EnabledIfSystemProperty(named = "api.tests.enabled", matches = "true")
    void customerCannotAccessAdminDashboard() {
        String email = "phase7.api." + System.currentTimeMillis() + "@example.test";

        String token =
            given()
                .contentType("application/json")
                .body("""
                    {
                      "fullName": "Phase Seven API Customer",
                      "email": "%s",
                      "password": "Phase7CustomerAa1"
                    }
                    """.formatted(email))
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(201)
                .extract()
                .path("token");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
            .get("/api/admin/dashboard")
            .then()
            .statusCode(403);
    }
}
