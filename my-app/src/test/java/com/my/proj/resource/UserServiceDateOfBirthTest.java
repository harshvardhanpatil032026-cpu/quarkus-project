package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.entity.User;
import com.my.proj.service.UserService;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

/** DEMO-239: UserService stores, keeps, clears and validates the date of birth (dd/mm/yyyy). */
@QuarkusTest
class UserServiceDateOfBirthTest {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Inject
    UserService service;

    private static String email() {
        return "svc-dob-" + UUID.randomUUID() + "@example.com";
    }

    private static String on(LocalDate d) {
        return d.format(FMT);
    }

    private LocalDate stored(String email) {
        return QuarkusTransaction.requiringNew().call(() -> service.getUserByEmail(email).getDateOfBirth());
    }

    @Test
    void createStoresTheDateOrNone() {
        String withDob = email();
        service.createUser("Ann Lee", withDob, "Passw0rd!x", "15/03/1990");
        assertEquals(LocalDate.of(1990, 3, 15), stored(withDob));

        String without = email();
        service.createUser("Ann Lee", without, "Passw0rd!x");
        assertNull(stored(without));
        String blank = email();
        service.createUser("Ann Lee", blank, "Passw0rd!x", "  ");
        assertNull(stored(blank));
    }

    @Test
    void updateKeepsSetsAndClears() {
        String email = email();
        service.createUser("Ann Lee", email, "Passw0rd!x", "15/03/1990");

        service.updateUser(email, "Bea Lee", null, null);
        assertEquals(LocalDate.of(1990, 3, 15), stored(email));

        service.updateUser(email, null, null, "01/02/2000");
        assertEquals(LocalDate.of(2000, 2, 1), stored(email));

        service.updateUser(email, null, null, "");
        assertNull(stored(email));
    }

    @Test
    void futureDateIsRefusedAndTodayAccepted() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.createUser("Ann Lee", email(), "Passw0rd!x", on(LocalDate.now().plusDays(1))));
        assertEquals("Date of birth cannot be in the future.", e.getMessage());
        service.createUser("Ann Lee", email(), "Passw0rd!x", on(LocalDate.now()));
    }

    @Test
    void olderThan120IsRefusedAndExactly120Accepted() {
        LocalDate limit = LocalDate.now().minusYears(120);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.createUser("Ann Lee", email(), "Passw0rd!x", on(limit.minusDays(1))));
        assertEquals(true, e.getMessage().startsWith("Date of birth is too far in the past"));
        service.createUser("Ann Lee", email(), "Passw0rd!x", on(limit));
    }

    @Test
    void malformedOrImpossibleDatesAreRefusedAndNothingIsCreated() {
        for (String bad : new String[] { "1990-03-15", "31/02/1990", "abc", "1/1/1990" }) {
            String email = email();
            assertThrows(IllegalArgumentException.class, () -> service.createUser("Ann Lee", email, "Passw0rd!x", bad));
            assertEquals(0L, User.count("email", email));
        }
    }

    @Test
    void aRefusedUpdateChangesNothing() {
        String email = email();
        service.createUser("Ann Lee", email, "Passw0rd!x", "15/03/1990");
        assertThrows(IllegalArgumentException.class, () -> service.updateUser(email, "Zed Zed", null, "01/01/1800"));
        assertEquals(LocalDate.of(1990, 3, 15), stored(email));
        assertEquals("Ann Lee", QuarkusTransaction.requiringNew().call(() -> service.getUserByEmail(email).getName()));
    }
}
