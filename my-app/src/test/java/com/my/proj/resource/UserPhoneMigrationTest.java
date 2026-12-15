package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/** DEMO-80: a user stored before V3 keeps working and reads back with phone = null. */
@QuarkusTest
class UserPhoneMigrationTest {

    @ConfigProperty(name = "quarkus.datasource.jdbc.url")
    String url;

    @ConfigProperty(name = "quarkus.datasource.username", defaultValue = "")
    String user;

    @ConfigProperty(name = "quarkus.datasource.password", defaultValue = "")
    String password;

    private Flyway flyway(String schema, String target) {
        return Flyway.configure().dataSource(url, user, password).schemas(schema).defaultSchema(schema)
            .locations("classpath:db/migration").target(target).load();
    }

    @Test
    void userCreatedBeforeV3HasNullPhoneAfterMigrating() throws Exception {
        String schema = "mig_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        try (Connection c = DriverManager.getConnection(url, user, password); Statement s = c.createStatement()) {
            s.execute("create schema " + schema);
            try {
                flyway(schema, "2").migrate();
                s.execute("insert into " + schema + ".users (id, name, email) values (1, 'Old User', 'old@example.com')");

                flyway(schema, "3").migrate();

                try (ResultSet rs = s.executeQuery(
                        "select name, phone from " + schema + ".users where email = 'old@example.com'")) {
                    rs.next();
                    assertEquals("Old User", rs.getString("name"), "the old row is untouched");
                    assertEquals(null, rs.getString("phone"), "the old row has no phone");
                }
            } finally {
                s.execute("drop schema if exists " + schema + " cascade");
            }
        }
    }
}
