package com.my.proj.resource;

import static com.my.proj.resource.TestAuth.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import com.my.proj.config.JwtConfig;
import io.smallrye.jwt.build.Jwt;
import java.time.Duration;
import java.util.Set;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/** DEMO-238: optional, validated city on users (create, update, view). */
@QuarkusTest
class UserResourceTest {

    @Inject
    EntityManager em;

    @Inject
    JwtConfig jwtConfig;

    private String register(String city) {
        String email = "city-" + UUID.randomUUID() + "@example.com";
        Map<String, Object> body = new HashMap<>(Map.of("name", "City User", "email", email, "password", "Old#Passw0rd"));
        if (city != null) {
            body.put("city", city);
        }
        given().contentType(ContentType.JSON).body(body).when().post("/users").then().statusCode(201);
        return email;
    }

    private ValidatableResponse update(String email, Map<String, Object> fields) {
        return given().contentType(ContentType.JSON).body(fields).when().patch("/users/email/{email}", email).then();
    }

    private Object storedCity(String email) {
        List<?> rows = em.createNativeQuery("select city from users where email = :e")
                .setParameter("e", email).getResultList();
        return rows.get(0);
    }

    // Criterion 1: valid city stored
    @Test
    void validCityIsStoredOnCreateAndUpdate() {
        String email = register("Saint-Denis O'Fallon St.");
        assertEquals("Saint-Denis O'Fallon St.", storedCity(email));
        update(email, Map.of("city", "Pune")).statusCode(200).body("city", equalTo("Pune"));
        assertEquals("Pune", storedCity(email));
    }

    // Criterion 2: empty city stores nothing
    @Test
    void emptyCityStoresNothing() {
        assertNull(storedCity(register("")));
        assertNull(storedCity(register(null)));
        String email = register("Pune");
        update(email, Map.of("city", "")).statusCode(200).body("city", nullValue());
        assertNull(storedCity(email));
    }

    // Criterion 3: extra spaces removed
    @Test
    void surroundingSpacesAreRemoved() {
        assertEquals("Pune", storedCity(register("   Pune  ")));
        String email = register(null);
        update(email, Map.of("city", "  New York ")).statusCode(200).body("city", equalTo("New York"));
        assertEquals("New York", storedCity(email));
    }

    // Criterion 4: only-spaces city is empty
    @Test
    void spacesOnlyCityIsEmpty() {
        assertNull(storedCity(register("    ")));
        String email = register("Pune");
        update(email, Map.of("city", "   ")).statusCode(200).body("city", nullValue());
        assertNull(storedCity(email));
    }

    // Criterion 5: invalid characters rejected
    @Test
    void invalidCharactersAreRejected() {
        String email = register("Pune");
        for (String bad : List.of("Pune123", "Pu#ne", "Pune!", "<b>Pune</b>")) {
            update(email, Map.of("city", bad)).statusCode(400).body("message", equalTo("Invalid city name"));
            given().contentType(ContentType.JSON)
                    .body(Map.of("name", "X Y", "email", "bad-" + UUID.randomUUID() + "@example.com",
                            "password", "Old#Passw0rd", "city", bad))
                    .when().post("/users").then().statusCode(400).body("message", containsString("Invalid city name"));
        }
        assertEquals("Pune", storedCity(email));
    }

    // Criterion 6: too long rejected, 100 accepted
    @Test
    void cityLongerThan100IsRejected() {
        String email = register(null);
        update(email, Map.of("city", "A".repeat(101))).statusCode(400).body("message", equalTo("City name too long"));
        update(email, Map.of("city", "A".repeat(100))).statusCode(200);
    }

    // Criteria 7 and 8: updating other details leaves the city alone
    @Test
    void updatingOtherDetailsKeepsCity() {
        String withCity = register("Pune");
        update(withCity, Map.of("name", "New Name")).statusCode(200)
                .body("name", equalTo("New Name")).body("city", equalTo("Pune"));
        assertEquals("Pune", storedCity(withCity));

        String noCity = register(null);
        update(noCity, Map.of("name", "New Name")).statusCode(200).body("city", nullValue());
        assertNull(storedCity(noCity));
    }

    // Criteria 9 and 10: city shown wherever the user is shown, blank when unset
    @Test
    void cityIsShownInUserDetails() {
        String withCity = register("Pune");
        String noCity = register(null);
        given().when().get("/users/email/{e}", withCity).then().statusCode(200).body("city", equalTo("Pune"));
        given().when().get("/users/email/{e}", noCity).then().statusCode(200).body("city", nullValue());
        Number id = (Number) em.createNativeQuery("select id from users where email = :e")
                .setParameter("e", withCity).getSingleResult();
        given().when().get("/users/{id}", id.longValue()).then().statusCode(200).body("city", equalTo("Pune"));
    }

    // Criteria 9 and 10 on the user's own profile view, GET /me
    @Test
    void cityIsShownOnMe() {
        for (String city : new String[] { "Pune", null }) {
            String email = register(city);
            Number id = (Number) em.createNativeQuery("select id from users where email = :e")
                    .setParameter("e", email).getSingleResult();
            String token = Jwt.issuer(jwtConfig.issuer()).subject(String.valueOf(id.longValue()))
                    .groups(Set.of("user")).expiresIn(Duration.ofMinutes(5)).sign();
            io.restassured.RestAssured.given().header("Authorization", "Bearer " + token)
                    .when().get("/me").then().statusCode(200)
                    .body("email", equalTo(email))
                    .body("city", city == null ? nullValue() : equalTo(city));
        }
    }

    // Business rule: the schema change keeps the column nullable for existing users
    @Test
    void cityColumnIsNullableVarchar100() {
        Object[] col = (Object[]) em.createNativeQuery(
                "select is_nullable, character_maximum_length from information_schema.columns "
                        + "where table_name = 'users' and column_name = 'city'").getSingleResult();
        assertEquals("YES", col[0]);
        assertEquals(100, ((Number) col[1]).intValue());
    }
}
