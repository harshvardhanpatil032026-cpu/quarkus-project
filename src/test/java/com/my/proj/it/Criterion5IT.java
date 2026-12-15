package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
public class Criterion5IT {

    @Test
    public void testFutureDateOfBirthIsRejected() {
        String requestBody = "{\"name\": \"John Doe\", \"email\": \"john.doe@example.com\", \"password\": \"P@ssw0rd123\", \"dateOfBirth\": \"2050-01-01\"}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(400)
            .body("message", is("Date of birth cannot be in the future."));
    }
}
