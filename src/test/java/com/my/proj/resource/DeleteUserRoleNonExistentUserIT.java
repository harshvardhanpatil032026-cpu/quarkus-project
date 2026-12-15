package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class DeleteUserRoleNonExistentUserIT {

    @Test
    public void testDeleteUserRoleWithNonExistentUserIdReturns404() {
        String nonExistentUserId = "99999";
        String roleCode = "admin";

        given()
            .when()
                .delete("/users/{id}/roles/{roleCode}", nonExistentUserId, roleCode)
            .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("message", is("User not found"));
    }
}
