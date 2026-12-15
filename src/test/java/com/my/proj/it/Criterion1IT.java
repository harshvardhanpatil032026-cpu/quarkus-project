package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
public class Criterion1IT {

    @Test
    public void testDateOfBirthOver120YearsRejected() {
        String requestBody = "{\"email\": \"test@example.com\", \"password\": \"Test123!\", \"dateOfBirth\": \"01/01/1900\"}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(400)
            .body(containsString("Date of birth is too far in the past"));
    }
}
