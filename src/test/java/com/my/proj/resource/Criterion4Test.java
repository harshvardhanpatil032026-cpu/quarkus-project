package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class Criterion4Test {

    @Test
    public void testHelloEndpointRemoved() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(404);
    }
}
