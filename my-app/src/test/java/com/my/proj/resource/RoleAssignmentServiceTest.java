package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.entity.User;
import com.my.proj.exception.RoleAlreadyAssignedException;
import com.my.proj.exception.RoleNotFoundException;
import com.my.proj.exception.SelfRoleChangeException;
import com.my.proj.exception.UserNotFoundException;
import com.my.proj.service.RoleAssignmentService;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/** DEMO-228: the business rules of RoleAssignmentService, without HTTP. */
@QuarkusTest
public class RoleAssignmentServiceTest {

    @Inject
    RoleAssignmentService service;

    @Inject
    EntityManager em;

    long createUser() {
        return QuarkusTransaction.requiringNew().call(() -> {
            User user = new User();
            user.setName("Service Test");
            user.setEmail(("s-" + UUID.randomUUID() + "@example.com").toLowerCase());
            user.setPasswordHash("not-a-real-hash");
            user.persist();
            return user.id;
        });
    }

    String createRole() {
        String code = "S_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        QuarkusTransaction.requiringNew().run(() -> em.createNativeQuery(
                "insert into roles (code, name, scope, system) values (:c, :c, 'PLATFORM', false)")
                .setParameter("c", code).executeUpdate());
        return code;
    }

    long count(String sql) {
        return ((Number) em.createNativeQuery(sql).getSingleResult()).longValue();
    }

    @Test
    void assignStoresTheGrantWithAssignerAndTimeAndAnAuditRow() {
        long actor = createUser();
        long target = createUser();
        String role = createRole();

        service.assign(actor, target, role);

        assertEquals(1, count("select count(*) from user_roles ur join roles r on r.id = ur.role_id "
                + "where ur.user_id = " + target + " and r.code = '" + role + "' "
                + "and ur.assigned_by = " + actor + " and ur.assigned_at is not null"));
        assertEquals(1, count("select count(*) from user_role_audit where user_id = " + target
                + " and role_code = '" + role + "' and action = 'ASSIGNED' and performed_by = " + actor
                + " and performed_at is not null"));
    }

    @Test
    void assigningTwiceThrowsAndLeavesOneGrantAndOneAuditRow() {
        long actor = createUser();
        long target = createUser();
        String role = createRole();
        service.assign(actor, target, role);

        assertThrows(RoleAlreadyAssignedException.class, () -> service.assign(actor, target, role));

        assertEquals(1, count("select count(*) from user_roles where user_id = " + target));
        assertEquals(1, count("select count(*) from user_role_audit where user_id = " + target));
    }

    @Test
    void assignToUnknownUserThrows() {
        long actor = createUser();
        String role = createRole();

        assertThrows(UserNotFoundException.class, () -> service.assign(actor, 987654321L, role));
    }

    @Test
    void assignUnknownRoleThrows() {
        long actor = createUser();
        long target = createUser();

        assertThrows(RoleNotFoundException.class, () -> service.assign(actor, target, "NO_SUCH_ROLE"));
    }

    @Test
    void assigningToYourselfThrowsAndStoresNothing() {
        long actor = createUser();
        String role = createRole();

        assertThrows(SelfRoleChangeException.class, () -> service.assign(actor, actor, role));

        assertEquals(0, count("select count(*) from user_roles where user_id = " + actor));
        assertEquals(0, count("select count(*) from user_role_audit where user_id = " + actor));
    }

    @Test
    void removeDeletesTheGrantAndAuditsIt() {
        long actor = createUser();
        long target = createUser();
        String role = createRole();
        service.assign(actor, target, role);

        service.remove(actor, target, role);

        assertEquals(0, count("select count(*) from user_roles where user_id = " + target));
        assertEquals(1, count("select count(*) from user_role_audit where user_id = " + target
                + " and role_code = '" + role + "' and action = 'REMOVED' and performed_by = " + actor));
    }

    @Test
    void removeRoleTheUserLacksThrowsAndAuditsNothing() {
        long actor = createUser();
        long target = createUser();
        String role = createRole();

        assertThrows(RoleNotFoundException.class, () -> service.remove(actor, target, role));

        assertEquals(0, count("select count(*) from user_role_audit where user_id = " + target));
    }

    @Test
    void removeFromUnknownUserOrOfUnknownRoleThrows() {
        long actor = createUser();
        long target = createUser();

        assertThrows(UserNotFoundException.class, () -> service.remove(actor, 987654321L, createRole()));
        assertThrows(RoleNotFoundException.class, () -> service.remove(actor, target, "NO_SUCH_ROLE"));
    }

    @Test
    void removingYourOwnRoleThrowsAndKeepsIt() {
        long actor = createUser();
        long other = createUser();
        String role = createRole();
        service.assign(other, actor, role);

        assertThrows(SelfRoleChangeException.class, () -> service.remove(actor, actor, role));

        assertEquals(1, count("select count(*) from user_roles where user_id = " + actor));
    }
}
