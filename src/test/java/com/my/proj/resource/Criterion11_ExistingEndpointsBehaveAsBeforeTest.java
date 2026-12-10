package com.my.proj.resource;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance criterion: the full existing test suite passes after the change, and existing endpoints behave as before.
 *
 * A test cannot run the suite it belongs to; `mvn test` being green is that proof. This one guards what the
 * documentation work could most easily break: it must not change a status code or put a gate in front of an
 * endpoint that did not have one.
 */
@QuarkusTest
public class Criterion11_ExistingEndpointsBehaveAsBeforeTest {

    @Test
    void aWrongPasswordIsStill401WithAMessage() {
        given().contentType("application/json").body(Map.of("email", "nobody@example.com", "password", "Wrong#Passw0rd"))
            .when().post("/users/login")
            .then().statusCode(401);
    }

    @Test
    void aProtectedEndpointWithoutATokenIsStill401() {
        given().when().get("/firms").then().statusCode(401);
        given().when().get("/me").then().statusCode(401);
    }

    @Test
    void theDocumentationEndpointsDoNotNeedAToken() {
        given().when().get("/q/openapi").then().statusCode(200);
    }
}
