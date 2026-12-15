package com.my.proj.resource;

import static com.my.proj.resource.TestAuth.given;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

/** DEMO-80: optional phone number on users. */
@QuarkusTest
class UserPhoneTest {

    private static Map<String, Object> body(String phone) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", "Phone Tester");
        m.put("email", "phone-" + UUID.randomUUID() + "@example.com");
        m.put("password", "Old#Passw0rd");
        if (phone != null) {
            m.put("phone", phone);
        }
        return m;
    }

    private long create(String phone) {
        return given().contentType(ContentType.JSON).body(body(phone))
            .when().post("/users").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    private void put(long id, Map<String, Object> b, int status) {
        given().contentType(ContentType.JSON).body(b).when().put("/users/{id}", id).then().statusCode(status);
    }

    @Test
    void createWithoutPhoneSavesNull() {
        given().contentType(ContentType.JSON).body(body(null))
            .when().post("/users").then().statusCode(201).body("phone", nullValue());
    }

    @Test
    void createWithPhoneReturnsAndStoresIt() {
        long id = create("+1-555 555-5555");
        given().when().get("/users/{id}", id).then().statusCode(200).body("phone", equalTo("+1-555 555-5555"));
    }

    @Test
    void putSetsChangesAndClearsPhone() {
        long id = create(null);
        put(id, Map.of("phone", "+44 20 7946 0958"), 204);
        given().when().get("/users/{id}", id).then().body("phone", equalTo("+44 20 7946 0958"));
        put(id, Map.of("phone", "1234567"), 204);
        given().when().get("/users/{id}", id).then().body("phone", equalTo("1234567"));
        put(id, new HashMap<>(Map.of()), 204);
        given().when().get("/users/{id}", id).then().body("phone", nullValue());
    }

    @Test
    void listIncludesPhoneField() {
        long id = create("1234567");
        given().when().get("/users").then().statusCode(200)
            .body("find { it.id == " + id + " }", hasEntry("phone", "1234567"));
    }

    @Test
    void invalidPhonesGive400() {
        for (String bad : new String[] {"abc1234567", "123456", "1234567890123456", "12-34 5x67", "++1234567", "123--4567"}) {
            given().contentType(ContentType.JSON).body(body(bad)).when().post("/users").then().statusCode(400);
        }
        long id = create("1234567");
        put(id, Map.of("phone", "12345"), 400);
        given().when().get("/users/{id}", id).then().body("phone", equalTo("1234567"));
    }

    @Test
    void putUnknownUserGives404() {
        put(999999999L, Map.of("phone", "1234567"), 404);
    }
}
