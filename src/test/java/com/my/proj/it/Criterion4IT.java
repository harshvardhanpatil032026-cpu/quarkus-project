package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
public class Criterion4IT {

    @Test
    public void testDateOfBirthVisibleOnlyToUser() {
        String requestBody = "{\"email\": \"test@example.com\", \"password\": \"Test123!\", \"dateOfBirth\": \"01/01/2000\"}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(201);

        given()
            .when()
            .get("/users/email/test@example.com")
            .then()
            .statusCode(200)
            .body("dateOfBirth", is("01/01/2000"));

        given()
            .when()
            .get("/users/email/other@example.com")
            .then()
            .statusCode(404);
    }
}
