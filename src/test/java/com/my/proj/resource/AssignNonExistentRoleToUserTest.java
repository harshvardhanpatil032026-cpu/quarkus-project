package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class AssignNonExistentRoleToUserTest {

    @Test
    public void testAssignNonExistentRoleToUser() {
        // Assuming user with id 1 exists but role 'nonexistent' does not
        given()
            .contentType(ContentType.JSON)
            .when()
            .post("/users/1/roles/nonexistent")
            .then()
            .statusCode(404)
            .body("message", equalTo("Role not found"));
    }
}