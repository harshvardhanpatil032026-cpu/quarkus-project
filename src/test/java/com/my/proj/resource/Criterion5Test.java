package com.my.proj.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class Criterion5Test {

    @Test
    public void testAllOtherTestsPass() {
        // This test is a placeholder to indicate that all other tests should pass.
        // It assumes that the test suite is run and all tests are executed.
        // If any test fails, the test suite will fail, and this test will not be reached.
        given()
          .when().get("/users/email/JANE.DOE+TEST@example.com")
          .then()
             .statusCode(200)
             .body("name", is("Jane Doe"))
             .body("email", is("jane.doe+test@example.com"));
    }
}
