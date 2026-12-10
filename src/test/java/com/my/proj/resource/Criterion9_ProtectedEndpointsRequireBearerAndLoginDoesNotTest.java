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

@QuarkusTest
public class Criterion9_ProtectedEndpointsRequireBearerAndLoginDoesNotTest {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final List<String> METHODS = List.of("get", "put", "post", "delete", "patch");

    /** One operation of the OpenAPI document. */
    record Op(String method, String path, JsonNode node) {
        String label() {
            return method.toUpperCase() + " " + path;
        }
    }

    JsonNode doc() throws IOException {
        String body = given().queryParam("format", "json").accept("application/json")
            .when().get("/q/openapi").then().statusCode(200).extract().asString();
        return MAPPER.readTree(body);
    }

    List<Op> operations(JsonNode doc) {
        List<Op> ops = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> paths = doc.path("paths").fields();
        while (paths.hasNext()) {
            Map.Entry<String, JsonNode> path = paths.next();
            for (String method : METHODS) {
                if (path.getValue().has(method)) {
                    ops.add(new Op(method, path.getKey(), path.getValue().get(method)));
                }
            }
        }
        return ops;
    }

    Op find(JsonNode doc, String method, String path) {
        return operations(doc).stream().filter(o -> o.method().equals(method) && o.path().equals(path)).findFirst()
            .orElseThrow(() -> new AssertionError(method.toUpperCase() + " " + path + " is not in the OpenAPI document"));
    }

    /** The security requirement an operation really has: its own, else the document's. */
    JsonNode effectiveSecurity(JsonNode doc, Op op) {
        return op.node().has("security") ? op.node().get("security") : doc.path("security");
    }

    boolean requiresBearer(JsonNode security) {
        for (JsonNode requirement : security) {
            if (requirement.has("bearerAuth")) {
                return true;
            }
        }
        return false;
    }

    JsonNode jsonContent(JsonNode holder) {
        return holder.path("content").path("application/json");
    }

    String applicationProperties() throws IOException {
        return Files.readString(Path.of("src/main/resources/application.properties"));
    }

    String property(String key) throws IOException {
        java.util.Properties p = new java.util.Properties();
        try (java.io.Reader in = Files.newBufferedReader(Path.of("src/main/resources/application.properties"))) {
            p.load(in);
        }
        return p.getProperty(key);
    }

    @Test
    void protectedEndpointsListBearerAuth() throws IOException {
        JsonNode doc = doc();
        for (String[] endpoint : new String[][] {{"post", "/firms"}, {"get", "/firms"}, {"get", "/roles"}, {"get", "/me"}}) {
            Op op = find(doc, endpoint[0], endpoint[1]);
            assertTrue(requiresBearer(effectiveSecurity(doc, op)), op.label() + " lists bearerAuth");
        }
    }

    @Test
    void loginListsNoSecurityRequirement() throws IOException {
        JsonNode doc = doc();
        Op login = find(doc, "post", "/users/login");
        assertFalse(requiresBearer(effectiveSecurity(doc, login)), "POST /users/login is public");
    }

    @Test
    void theDocumentationMatchesTheCodeForALoginWithoutAToken() {
        // The document says login is public; the running application agrees (a wrong password is 401, not a permission error).
        given().contentType("application/json").body(Map.of("email", "nobody@example.com", "password", "Wrong#Passw0rd"))
            .when().post("/users/login").then().statusCode(401);
    }
}
