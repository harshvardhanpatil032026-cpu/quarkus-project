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

public class Criterion12_ReadmeExplainsTheDocumentationTest {

    String readme() throws IOException {
        return Files.readString(Path.of("README.md"));
    }

    @Test
    void sayWhereToOpenSwaggerUiAndTheDocument() throws IOException {
        String text = readme();
        assertTrue(text.contains("/q/swagger-ui"), "names the Swagger UI address");
        assertTrue(text.contains("/q/openapi"), "names the OpenAPI document address");
    }

    @Test
    void sayHowToDocumentANewEndpoint() throws IOException {
        String text = readme();
        assertTrue(text.contains("@Operation"), "mentions @Operation");
        assertTrue(text.contains("@APIResponse"), "mentions @APIResponse");
        assertTrue(text.contains("@SecurityRequirement"), "mentions @SecurityRequirement");
    }
}
