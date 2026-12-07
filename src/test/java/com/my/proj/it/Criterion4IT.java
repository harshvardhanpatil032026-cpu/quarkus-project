package com.my.proj.it;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class Criterion4IT {

    @Test
    public void testCityDisplayedInUserProfile() {
        given()
            .when()
            .get("/users/1") // Assuming the route to get user profile is /users/{id}
            .then()
            .statusCode(200)
            .body("city", equalTo("Existing City")); // Assuming the existing city is 'Existing City'
    }
}
