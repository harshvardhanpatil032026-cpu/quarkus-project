package com.my.proj.resource;

import static com.my.proj.resource.TestAuth.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.config.JwtConfig;
import com.my.proj.entity.User;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.smallrye.jwt.build.Jwt;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/**
 * DEMO-239: optional date of birth (dd/mm/yyyy) on POST /users and PATCH /users/email/{email}, shown
 * on GET /users/email/{email} only to the user themselves.
 */
@QuarkusTest
class UserDateOfBirthTest {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String PASSWORD = "Old#Passw0rd";

    @Inject
    EntityManager em;

    @Inject
    JwtConfig jwtConfig;

    private static String email() {
        return "dob-" + UUID.randomUUID() + "@example.com";
    }

    private static String ago(int years) {
        return LocalDate.now().minusYears(years).format(FMT);
    }

    private io.restassured.response.ValidatableResponse register(String email, String dob) {
        Map<String, Object> body = new java.util.HashMap<>(
                Map.of("name", "Dob User", "email", email, "password", PASSWORD));
        if (dob != null) {
            body.put("dateOfBirth", dob);
        }
        return given().contentType(ContentType.JSON).body(body).when().post("/users").then();
    }

    private io.restassured.response.ValidatableResponse patch(String email, Map<String, Object> body) {
        return given().contentType(ContentType.JSON).body(body).when().patch("/users/email/{e}", email).then();
    }

    private Object storedDob(String email) {
        List<?> rows = em.createNativeQuery("select date_of_birth from users where email = :e")
                .setParameter("e", email).getResultList();
        return rows.get(0);
    }

    /** A caller with user:read who is the user with this email: sees their own date of birth. */
    private RequestSpecification asSelf(String email) {
        long id = QuarkusTransaction.requiringNew().call(() -> {
            User user = User.find("email", email).firstResult();
            em.createNativeQuery("insert into user_roles (user_id, role_id, assigned_at) "
                    + "select :u, r.id, now() from roles r where r.code = 'PLATFORM_ADMIN'")
                    .setParameter("u", user.id).executeUpdate();
            return user.id;
        });
        String token = Jwt.issuer(jwtConfig.issuer()).subject(String.valueOf(id))
                .groups(Set.of("user")).expiresIn(Duration.ofMinutes(5)).sign();
        return RestAssured.given().header("Authorization", "Bearer " + token);
    }

    @Test
    void dateOfBirthIsAcceptedOnRegistrationAndStored() {
        String email = email();
        register(email, "15/03/1990").statusCode(201).body("$", not(hasKey("dateOfBirth")));
        assertEquals(LocalDate.parse("1990-03-15"), storedDob(email));
    }

    @Test
    void dateOfBirthIsOptionalOnRegistration() {
        String email = email();
        register(email, null).statusCode(201);
        assertNull(storedDob(email));
    }

    @Test
    void theUserSeesTheirOwnDateOfBirthButOthersDoNot() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);

        asSelf(email).when().get("/users/email/{e}", email).then().statusCode(200)
                .body("dateOfBirth", equalTo("15/03/1990"));
        given().when().get("/users/email/{e}", email).then().statusCode(200)
                .body("$", not(hasKey("dateOfBirth")));
        given().when().get("/users").then().statusCode(200)
                .body("[0]", not(hasKey("dateOfBirth")));
    }

    @Test
    void lookupByIdFollowsTheSameVisibilityRule() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);
        long id = ((Number) em.createNativeQuery("select id from users where email = :e")
                .setParameter("e", email).getSingleResult()).longValue();
        asSelf(email).when().get("/users/{id}", id).then().statusCode(200).body("dateOfBirth", equalTo("15/03/1990"));
        given().when().get("/users/{id}", id).then().statusCode(200).body("$", not(hasKey("dateOfBirth")));
    }

    @Test
    void aUserWithoutDateOfBirthSeesItBlank() {
        String email = email();
        register(email, null).statusCode(201);
        asSelf(email).when().get("/users/email/{e}", email).then().statusCode(200)
                .body("$", not(hasKey("dateOfBirth")));
    }

    @Test
    void futureDateIsRejectedWithAClearMessage() {
        String email = email();
        register(email, LocalDate.now().plusDays(1).format(FMT)).statusCode(400)
                .body("message", equalTo("Date of birth cannot be in the future."));
        assertEquals(0, em.createNativeQuery("select count(*) from users where email = :e")
                .setParameter("e", email).getResultList().stream().mapToInt(o -> ((Number) o).intValue()).sum());
    }

    @Test
    void dateMoreThan120YearsAgoIsRejectedWithAClearMessage() {
        register(email(), "01/01/1900").statusCode(400)
                .body("message", containsString("Date of birth is too far in the past"));
        register(email(), ago(121)).statusCode(400)
                .body("message", containsString("Date of birth is too far in the past"));
    }

    @Test
    void exactly120YearsAgoAndTodayAreAccepted() {
        register(email(), ago(120)).statusCode(201);
        register(email(), ago(0)).statusCode(201);
    }

    @Test
    void wrongFormatOrImpossibleDateIsRejected() {
        for (String bad : List.of("1990-03-15", "15-03-1990", "1/1/1990", "abc")) {
            register(email(), bad).statusCode(400).body("message", containsString("dd/mm/yyyy"));
        }
        register(email(), "31/02/1990").statusCode(400).body("message", containsString("real date"));
    }

    @Test
    void updateSetsAndChangesTheDateOfBirth() {
        String email = email();
        register(email, null).statusCode(201);
        patch(email, Map.of("dateOfBirth", "01/02/2000")).statusCode(200);
        assertEquals(LocalDate.parse("2000-02-01"), storedDob(email));
        patch(email, Map.of("dateOfBirth", "03/04/1999")).statusCode(200);
        assertEquals(LocalDate.parse("1999-04-03"), storedDob(email));
    }

    @Test
    void updatingOtherDetailsKeepsTheDateOfBirth() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);
        patch(email, Map.of("name", "New Name")).statusCode(200).body("name", equalTo("New Name"));
        assertEquals(LocalDate.parse("1990-03-15"), storedDob(email));
    }

    @Test
    void anEmptyDateOfBirthRemovesIt() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);
        patch(email, Map.of("dateOfBirth", "")).statusCode(200);
        assertNull(storedDob(email));
    }

    @Test
    void invalidDateOnUpdateIsRejectedAndNothingChanges() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);
        patch(email, Map.of("dateOfBirth", LocalDate.now().plusYears(1).format(FMT))).statusCode(400)
                .body("message", equalTo("Date of birth cannot be in the future."));
        patch(email, Map.of("dateOfBirth", "01/01/1850")).statusCode(400)
                .body("message", containsString("too far in the past"));
        assertEquals(LocalDate.parse("1990-03-15"), storedDob(email));
    }

    @Test
    void updateWithNoFieldsIsStillRefused() {
        String email = email();
        register(email, null).statusCode(201);
        patch(email, Map.of()).statusCode(400);
    }

    @Test
    void withoutATokenIsUnauthorized() {
        RestAssured.given().contentType(ContentType.JSON).body(Map.of("dateOfBirth", "01/01/2000"))
                .when().patch("/users/email/{e}", "someone@example.com").then().statusCode(401);
        RestAssured.given().header("Authorization", "Bearer not-a-jwt")
                .when().get("/users/email/{e}", "someone@example.com").then().statusCode(401);
    }

    @Test
    void aUserWithoutPermissionIsForbidden() {
        String email = email();
        register(email, "15/03/1990").statusCode(201);
        long noRoles = QuarkusTransaction.requiringNew().call(() -> {
            User user = new User();
            user.setName("No Roles");
            user.setEmail(email());
            user.setPasswordHash("not-a-real-hash");
            user.persist();
            return user.id;
        });
        String token = Jwt.issuer(jwtConfig.issuer()).subject(String.valueOf(noRoles))
                .groups(Set.of("user")).expiresIn(Duration.ofMinutes(5)).sign();
        RestAssured.given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body(Map.of("dateOfBirth", "01/01/2000"))
                .when().patch("/users/email/{e}", email).then().statusCode(403);
    }
}
