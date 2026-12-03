package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class AssignRoleToNonExistentUserTest {

    @Test
    public void testAssignRoleToNonExistentUser() {
        // Assuming no user with id 999 exists
        given()
            .contentType(ContentType.JSON)
            .when()
            .post("/users/999/roles/admin")
            .then()
            .statusCode(404)
            .body("message", equalTo("User not found"));
    }
}