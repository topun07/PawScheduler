package com.paws.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = PawsApplication.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        // Use H2 in PostgreSQL mode for the app test, too
        "spring.datasource.url=jdbc:h2:mem:paws;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driverClassName=org.h2.Driver",

        // Build schema from entities for this test (no Flyway)
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",

        // Turn these off so Postgres-only SQL doesn't run
        "spring.sql.init.mode=never",
        "spring.flyway.enabled=false"
})
class ApiApplicationTests {

    @Test
    void contextLoads() {
        // If the Spring context starts, this passes.
    }
}
