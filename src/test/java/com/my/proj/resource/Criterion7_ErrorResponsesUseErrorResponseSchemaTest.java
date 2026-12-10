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
public class Criterion7_ErrorResponsesUseErrorResponseSchemaTest {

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

    static final Set<String> ERRORS = Set.of("400", "401", "403", "404");

    @Test
    void everyDocumentedErrorUsesTheSharedSchema() throws IOException {
        JsonNode doc = doc();
        List<String> problems = new ArrayList<>();
        int seen = 0;
        for (Op op : operations(doc)) {
            Iterator<Map.Entry<String, JsonNode>> responses = op.node().path("responses").fields();
            while (responses.hasNext()) {
                Map.Entry<String, JsonNode> response = responses.next();
                if (!ERRORS.contains(response.getKey())) {
                    continue;
                }
                seen++;
                String ref = jsonContent(response.getValue()).path("schema").path("$ref").asText();
                if (!ref.endsWith("/ErrorResponse")) {
                    problems.add(op.label() + " " + response.getKey() + " uses '" + ref + "', not ErrorResponse");
                }
            }
        }
        assertTrue(seen > 0, "the document documents at least one error response");
        assertEquals(List.of(), problems);
    }

    @Test
    void errorResponseHasAStringMessage() throws IOException {
        JsonNode schema = doc().path("components").path("schemas").path("ErrorResponse");
        assertEquals("string", schema.path("properties").path("message").path("type").asText());
    }
}
