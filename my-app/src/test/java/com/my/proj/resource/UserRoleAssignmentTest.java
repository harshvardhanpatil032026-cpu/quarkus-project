package com.my.proj.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.config.JwtConfig;
import com.my.proj.entity.User;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.specification.RequestSpecification;
import io.smallrye.jwt.build.Jwt;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/**
 * DEMO-228: POST /users/{id}/roles/{roleCode} and DELETE /users/{id}/roles/{roleCode}.
 * Covers the brief's acceptance criteria plus auth (401/403), the self-change rule and the audit log.
 */
@QuarkusTest
public class UserRoleAssignmentTest {

    static final String ADMIN = "PLATFORM_ADMIN";

    @Inject
    EntityManager em;

    @Inject
    JwtConfig jwtConfig;

    long createUser(String... roleCodes) {
        return QuarkusTransaction.requiringNew().call(() -> {
            User user = new User();
            user.setName("Test User");
            user.setEmail(("u-" + UUID.randomUUID() + "@example.com").toLowerCase());
            user.setPasswordHash("not-a-real-hash");
            user.persist();
            for (String role : roleCodes) {
                grant(user.id, role);
            }
            return user.id;
        });
    }

    String createRole() {
        String code = "R_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        QuarkusTransaction.requiringNew().run(() -> em.createNativeQuery(
                "insert into roles (code, name, scope, system) values (:c, :c, 'PLATFORM', false)")
                .setParameter("c", code).executeUpdate());
        return code;
    }

    void grant(long userId, String roleCode) {
        int linked = em.createNativeQuery("insert into user_roles (user_id, role_id, assigned_at) "
                + "select :u, r.id, now() from roles r where r.code = :c")
                .setParameter("u", userId).setParameter("c", roleCode).executeUpdate();
        assertEquals(1, linked);
    }

    RequestSpecification asUser(long userId) {
        String token = Jwt.issuer(jwtConfig.issuer()).subject(String.valueOf(userId))
                .groups(Set.of("user")).expiresIn(Duration.ofMinutes(5)).sign();
        return given().header("Authorization", "Bearer " + token);
    }

    long count(String sql) {
        return ((Number) em.createNativeQuery(sql).getSingleResult()).longValue();
    }

    long userRoleCount(long userId, String roleCode) {
        return count("select count(*) from user_roles ur join roles r on r.id = ur.role_id "
                + "where ur.user_id = " + userId + " and r.code = '" + roleCode + "'");
    }

    long auditCount(long userId, String roleCode, String action, long by) {
        return count("select count(*) from user_role_audit where user_id = " + userId + " and role_code = '"
                + roleCode + "' and action = '" + action + "' and performed_by = " + by);
    }

    // ---- POST

    @Test
    void assignRoleReturns200AndStoresWhoAndWhen() {
        long admin = createUser(ADMIN);
        long target = createUser();
        String role = createRole();

        asUser(admin).when().post("/users/{id}/roles/{role}", target, role)
                .then().statusCode(200).body("message", equalTo("Role assigned successfully"));

        assertEquals(1, userRoleCount(target, role));
        assertEquals(1, count("select count(*) from user_roles ur join roles r on r.id = ur.role_id "
                + "where ur.user_id = " + target + " and r.code = '" + role + "' "
                + "and ur.assigned_by = " + admin + " and ur.assigned_at is not null"));
        assertEquals(1, auditCount(target, role, "ASSIGNED", admin));
    }

    @Test
    void assignToUnknownUserReturns404() {
        long admin = createUser(ADMIN);

        asUser(admin).when().post("/users/{id}/roles/{role}", 987654321L, createRole())
                .then().statusCode(404);
    }

    @Test
    void assignUnknownRoleReturns404() {
        long admin = createUser(ADMIN);
        long target = createUser();

        asUser(admin).when().post("/users/{id}/roles/{role}", target, "NO_SUCH_ROLE")
                .then().statusCode(404).body("message", equalTo("Role not found"));
    }

    @Test
    void assignRoleTheUserAlreadyHasReturns409AndAddsNoSecondGrant() {
        long admin = createUser(ADMIN);
        String role = createRole();
        long target = createUser(role);

        asUser(admin).when().post("/users/{id}/roles/{role}", target, role)
                .then().statusCode(409).body("message", equalTo("User already has this role"));

        assertEquals(1, userRoleCount(target, role));
        assertEquals(0, auditCount(target, role, "ASSIGNED", admin));
    }

    @Test
    void assignWithoutTokenReturns401() {
        given().when().post("/users/{id}/roles/{role}", createUser(), createRole()).then().statusCode(401);
    }

    @Test
    void assignWithoutRoleAssignPermissionReturns403AndChangesNothing() {
        long caller = createUser();
        long target = createUser();
        String role = createRole();

        asUser(caller).when().post("/users/{id}/roles/{role}", target, role).then().statusCode(403);

        assertEquals(0, userRoleCount(target, role));
    }

    @Test
    void assigningARoleToYourselfReturns403() {
        long admin = createUser(ADMIN);
        String role = createRole();

        asUser(admin).when().post("/users/{id}/roles/{role}", admin, role)
                .then().statusCode(403).body("message", equalTo("You cannot change your own roles"));

        assertEquals(0, userRoleCount(admin, role));
    }

    @Test
    void blankRoleCodeReturns400() {
        long admin = createUser(ADMIN);
        long target = createUser();

        asUser(admin).when().post("/users/{id}/roles/{role}", target, " ")
                .then().statusCode(400).body("message", equalTo("role code is required"));
    }

    // ---- DELETE

    @Test
    void removeRoleReturns204AndRecordsIt() {
        long admin = createUser(ADMIN);
        String role = createRole();
        long target = createUser(role);

        asUser(admin).when().delete("/users/{id}/roles/{role}", target, role).then().statusCode(204);

        assertEquals(0, userRoleCount(target, role));
        assertEquals(1, auditCount(target, role, "REMOVED", admin));
    }

    @Test
    void removeFromUnknownUserReturns404() {
        long admin = createUser(ADMIN);

        asUser(admin).when().delete("/users/{id}/roles/{role}", 987654321L, createRole())
                .then().statusCode(404);
    }

    @Test
    void removeUnknownRoleReturns404() {
        long admin = createUser(ADMIN);
        long target = createUser();

        asUser(admin).when().delete("/users/{id}/roles/{role}", target, "NO_SUCH_ROLE")
                .then().statusCode(404).body("message", equalTo("Role not found"));
    }

    @Test
    void removeRoleTheUserDoesNotHaveReturns404() {
        long admin = createUser(ADMIN);
        long target = createUser();

        asUser(admin).when().delete("/users/{id}/roles/{role}", target, createRole()).then().statusCode(404);
    }

    @Test
    void removeWithoutTokenReturns401() {
        given().when().delete("/users/{id}/roles/{role}", createUser(), createRole()).then().statusCode(401);
    }

    @Test
    void removeWithoutRoleAssignPermissionReturns403AndKeepsTheRole() {
        long caller = createUser();
        String role = createRole();
        long target = createUser(role);

        asUser(caller).when().delete("/users/{id}/roles/{role}", target, role).then().statusCode(403);

        assertEquals(1, userRoleCount(target, role));
    }

    @Test
    void removingYourOwnRoleReturns403AndKeepsIt() {
        long admin = createUser(ADMIN);

        asUser(admin).when().delete("/users/{id}/roles/{role}", admin, ADMIN).then().statusCode(403);

        assertEquals(1, userRoleCount(admin, ADMIN));
    }
}
