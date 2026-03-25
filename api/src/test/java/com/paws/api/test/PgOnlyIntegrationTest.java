package com.paws.api.test;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base for integration tests that MUST run on PostgreSQL Testcontainers.
 * If Docker is not running, tests will fail fast (which is what we want).
 */
@Testcontainers
@ActiveProfiles("test")
public abstract class PgOnlyIntegrationTest {

    @Container
    @SuppressWarnings("resource")
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("pawstest")
                    .withUsername("pawstest")
                    .withPassword("pawstest");

    @DynamicPropertySource
    static void applyProps(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
        r.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        // Let Hibernate create/drop schema for tests (or enable Flyway if you prefer)
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        // Ensure Boot does not try to swap in an embedded DB
        r.add("spring.test.database.replace", () -> "NONE");
    }
}
