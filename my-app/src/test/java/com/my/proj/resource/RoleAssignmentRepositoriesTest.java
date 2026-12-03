package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.entity.Role;
import com.my.proj.entity.User;
import com.my.proj.entity.UserRole;
import com.my.proj.repository.RoleRepository;
import com.my.proj.repository.UserRoleRepository;
import com.my.proj.service.AccessControlSeeder;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/** DEMO-228: the two repository queries the role assignment service relies on. */
@QuarkusTest
public class RoleAssignmentRepositoriesTest {

    @Inject
    RoleRepository roleRepository;

    @Inject
    UserRoleRepository userRoleRepository;

    @Inject
    EntityManager em;

    long createUser() {
        return QuarkusTransaction.requiringNew().call(() -> {
            User user = new User();
            user.setName("Repo Test");
            user.setEmail(("r-" + UUID.randomUUID() + "@example.com").toLowerCase());
            user.setPasswordHash("not-a-real-hash");
            user.persist();
            return user.id;
        });
    }

    @Test
    void findByCodeReturnsTheRoleOrNull() {
        Role found = QuarkusTransaction.requiringNew().call(() -> roleRepository.findByCode(AccessControlSeeder.PLATFORM_ADMIN));
        assertNotNull(found);
        assertEquals(AccessControlSeeder.PLATFORM_ADMIN, found.getCode());

        assertNull(QuarkusTransaction.requiringNew().call(() -> roleRepository.findByCode("NO_SUCH_ROLE")));
    }

    @Test
    void findByUserAndRoleReturnsTheGrantOnlyForThatPair() {
        long holder = createUser();
        long other = createUser();
        Long roleId = QuarkusTransaction.requiringNew().call(() -> {
            Role role = roleRepository.findByCode(AccessControlSeeder.PLATFORM_ADMIN);
            UserRole grant = new UserRole();
            grant.setUser(em.find(User.class, holder));
            grant.setRole(role);
            grant.setAssignedAt(java.time.Instant.now());
            userRoleRepository.persist(grant);
            return role.getId();
        });

        assertNotNull(QuarkusTransaction.requiringNew().call(() -> userRoleRepository.findByUserAndRole(holder, roleId)));
        assertNull(QuarkusTransaction.requiringNew().call(() -> userRoleRepository.findByUserAndRole(other, roleId)));
        assertNull(QuarkusTransaction.requiringNew().call(() -> userRoleRepository.findByUserAndRole(holder, -1L)));
    }
}
