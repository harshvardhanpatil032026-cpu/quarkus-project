package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;

@QuarkusTest
public class RemoveRoleFromUserTest {

    @Test
    public void testRemoveRoleFromUser() {
        // Assuming user with id 1 has role 'admin'
        given()
            .contentType(ContentType.JSON)
            .when()
            .delete("/users/1/roles/admin")
            .then()
            .statusCode(204);
    }
}