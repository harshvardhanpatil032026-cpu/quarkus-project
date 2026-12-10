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
public class Criterion3_SwaggerUiServedInTestProfileTest {

    @Test
    void swaggerUiPageIsServed() {
        String body = given().accept("text/html")
            .when().get("/q/swagger-ui/")
            .then().statusCode(200).extract().asString();
        assertTrue(body.toLowerCase().contains("swagger"), "the page is Swagger UI");
    }

    @Test
    void swaggerUiNeedsNoToken() {
        given().when().get("/q/swagger-ui/").then().statusCode(200);
    }
}
