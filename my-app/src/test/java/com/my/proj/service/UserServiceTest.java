package com.my.proj.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.entity.User;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

/** DEMO-238: how UserService stores, clears and preserves the optional city. */
@QuarkusTest
class UserServiceTest {

    @Inject
    UserService userService;

    private User create(String city) {
        return userService.createUser("City User", "svc-" + UUID.randomUUID() + "@example.com", "Old#Passw0rd", city);
    }

    @Test
    void createStoresTrimmedCity() {
        assertEquals("Pune", create("  Pune ").getCity());
    }

    @Test
    void createWithNullOrBlankCityStoresNone() {
        assertNull(create(null).getCity());
        assertNull(create("   ").getCity());
    }

    @Test
    void updateSetsAndTrimsCity() {
        User user = create(null);
        assertEquals("New York", userService.updateUser(user.getEmail(), null, null, " New York ").getCity());
    }

    @Test
    void updateWithBlankCityClearsIt() {
        User user = create("Pune");
        assertNull(userService.updateUser(user.getEmail(), null, null, "  ").getCity());
    }

    @Test
    void updateWithNullCityKeepsExistingCity() {
        User user = create("Pune");
        User updated = userService.updateUser(user.getEmail(), "New Name", null, null);
        assertEquals("New Name", updated.getName());
        assertEquals("Pune", updated.getCity());
    }

    @Test
    void updateWithNullCityKeepsNoCity() {
        User user = create(null);
        assertNull(userService.updateUser(user.getEmail(), "New Name", null, null).getCity());
    }
}
