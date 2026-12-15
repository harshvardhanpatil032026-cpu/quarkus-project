package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class DeleteUserRoleNonExistentRoleIT {

    @Test
    public void testDeleteUserRoleWithNonExistentRoleCodeReturns404() {
        String userId = "1"; // Assuming there is a user with ID 1 for testing
        String nonExistentRoleCode = "nonexistentrole";

        given()
            .when()
                .delete("/users/{id}/roles/{roleCode}", userId, nonExistentRoleCode)
            .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("message", is("Role not found"));
    }
}
