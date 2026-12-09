package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.my.proj.entity.User;
import com.my.proj.repository.UserRepository;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/** DEMO-239 (V6 migration): users.date_of_birth exists as a nullable date and round-trips through the entity. */
@QuarkusTest
class UserDateOfBirthSchemaTest {

    @Inject
    EntityManager em;

    @Inject
    UserRepository userRepository;

    @Test
    void columnIsANullableDate() {
        List<?> rows = em.createNativeQuery("select data_type, is_nullable from information_schema.columns "
                + "where table_name = 'users' and column_name = 'date_of_birth' and table_schema = current_schema()")
                .getResultList();
        assertEquals(1, rows.size());
        Object[] row = (Object[]) rows.get(0);
        assertEquals("date", row[0]);
        assertEquals("YES", row[1]);
    }

    @Test
    void dateRoundTripsAndOldRowsHaveNone() {
        String email = "schema-dob-" + UUID.randomUUID() + "@example.com";
        QuarkusTransaction.requiringNew().run(() -> {
            User u = new User();
            u.setName("Schema Test");
            u.setEmail(email);
            u.setPasswordHash("not-a-real-hash");
            u.setDateOfBirth(LocalDate.of(1985, 12, 31));
            userRepository.persist(u);
            User old = new User();
            old.setName("Old Row");
            old.setEmail("old-" + email);
            old.setPasswordHash("not-a-real-hash");
            userRepository.persist(old);
        });
        QuarkusTransaction.requiringNew().run(() -> {
            assertEquals(LocalDate.of(1985, 12, 31), userRepository.find("email", email).firstResult().getDateOfBirth());
            assertNull(userRepository.find("email", "old-" + email).firstResult().getDateOfBirth());
        });
    }
}
