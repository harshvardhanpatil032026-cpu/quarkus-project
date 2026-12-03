package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class AssignRoleToUserTest {

    @Test
    public void testAssignRoleToUser() {
        // Assuming user with id 1 and role 'admin' exist for testing
        given()
            .contentType(ContentType.JSON)
            .when()
            .post("/users/1/roles/admin")
            .then()
            .statusCode(200)
            .body("message", equalTo("Role assigned successfully"));
    }
}