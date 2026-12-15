package com.my.proj.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/** DEMO-237: the generated OpenAPI document lists the two role endpoints with their responses. */
@QuarkusTest
public class RoleAssignmentOpenApiTest {

    static final String PATH = "paths.'/users/{id}/roles/{roleCode}'";

    @Test
    void postIsDocumentedWithItsStatusCodes() {
        given().when().get("/q/openapi?format=json")
                .then().statusCode(200)
                .body(PATH + ".post.summary", org.hamcrest.Matchers.equalTo("Assign a role to a user"))
                .body(PATH + ".post.responses", hasKey("200"))
                .body(PATH + ".post.responses", hasKey("401"))
                .body(PATH + ".post.responses", hasKey("403"))
                .body(PATH + ".post.responses", hasKey("404"))
                .body(PATH + ".post.responses", hasKey("409"));
    }

    @Test
    void deleteIsDocumentedWithItsStatusCodes() {
        given().when().get("/q/openapi?format=json")
                .then().statusCode(200)
                .body(PATH + ".delete.summary", org.hamcrest.Matchers.equalTo("Remove a role from a user"))
                .body(PATH + ".delete.responses", hasKey("204"))
                .body(PATH + ".delete.responses", hasKey("401"))
                .body(PATH + ".delete.responses", hasKey("403"))
                .body(PATH + ".delete.responses", hasKey("404"))
                .body(PATH + ".delete.responses", not(hasKey("409")));
    }
}
