package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;

@QuarkusTest
public class Criterion2IT {

    @Test
    public void testExistingUserWithoutDateOfBirth() {
        String requestBody = "{\"email\": \"existing@example.com\", \"password\": \"Existing123!\"}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(201);

        given()
            .when()
            .get("/users/email/existing@example.com")
            .then()
            .statusCode(200)
            .body(not(hasKey("dateOfBirth")));
    }
}
