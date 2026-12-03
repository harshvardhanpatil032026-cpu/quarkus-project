package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class AssignExistingRoleToUserTest {

    @Test
    public void testAssignExistingRoleToUser() {
        // Assuming user with id 1 already has role 'admin'
        given()
            .contentType(ContentType.JSON)
            .when()
            .post("/users/1/roles/admin")
            .then()
            .statusCode(409)
            .body("message", equalTo("User already has this role"));
    }
}