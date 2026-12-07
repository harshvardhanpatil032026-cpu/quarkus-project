package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class Criterion1IT {

    @Test
    public void testCityNameTooLong() {
        String longCityName = "A".repeat(101);
        String requestBody = String.format("{\"city\": \"%s\"}", longCityName);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .put("/users/1") // Assuming the route to update user details is /users/{id}
            .then()
            .statusCode(400)
            .body("message", equalTo("City name too long"));
    }
}
