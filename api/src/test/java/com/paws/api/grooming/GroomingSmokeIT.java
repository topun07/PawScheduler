package com.paws.api.grooming;

import com.paws.api.test.PgOnlyIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GroomingSmokeIT extends PgOnlyIntegrationTest {

    @Autowired MockMvc mvc;

    private static final String CUSTOMER_ID = "11111111-1111-1111-1111-111111111111";
    private static final String PET_ID      = "02db1332-afb7-4391-81f0-bdf7f2d5b9f9";
    private static final String GROOMER_ID  = "22222222-2222-2222-2222-222222222222";

    // Ensure minimal domain data exists
    @Sql(statements = {
            "CREATE TABLE IF NOT EXISTS grooming_appointments (" +
                    " id UUID PRIMARY KEY," +
                    " created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()," +
                    " customer_id UUID NOT NULL," +
                    " desired_minutes INTEGER," +
                    " groomer_id UUID," +
                    " notes VARCHAR(200)," +
                    " pet_id UUID NOT NULL," +
                    " scheduled_at TIMESTAMPTZ NOT NULL," +
                    " service VARCHAR(32) NOT NULL," +
                    " status  VARCHAR(32) NOT NULL" +
                    ")",
            "INSERT INTO customers (id, first_name, last_name, email, first_time) " +
                    "VALUES ('" + CUSTOMER_ID + "'::uuid, 'Test', 'Customer', 'test.customer@example.com', TRUE) " +
                    "ON CONFLICT (id) DO NOTHING",
            "INSERT INTO pets (id, customer_id, name, created_at, weight_lbs) " +
                    "VALUES ('" + PET_ID + "'::uuid, '" + CUSTOMER_ID + "'::uuid, 'Fido', NOW(), 20.5) " +
                    "ON CONFLICT (id) DO NOTHING",
            "CREATE TABLE IF NOT EXISTS groomers (" +
                    " id VARCHAR(64) PRIMARY KEY," +
                    " name VARCHAR(120) NOT NULL," +
                    " break_between_min INTEGER NOT NULL," +
                    " max_concurrent INTEGER NOT NULL," +
                    " work_start_hour INTEGER," +
                    " work_end_hour INTEGER" +
                    ")",
            "INSERT INTO groomers (id, name, break_between_min, max_concurrent, work_start_hour, work_end_hour) " +
                    "VALUES ('" + GROOMER_ID + "', 'Jane Groomer', 10, 1, 8, 17) " +
                    "ON CONFLICT (id) DO NOTHING"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = {
            "TRUNCATE TABLE grooming_appointments",
            "DELETE FROM groomers",
            "DELETE FROM pets",
            "DELETE FROM customers"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @WithMockUser(roles = "GROOMER")
    @Test
    void schedule_then_conflict_then_availability() throws Exception {
        // 1) Happy path schedule -> 201
        String body = """
      {
        "petId": "%s",
        "customerId": "%s",
        "groomerId": "%s",
        "scheduledAt": "2025-09-15T10:00:00Z",
        "desiredMinutes": 90,
        "service": "FULL_GROOM"
      }
    """.formatted(PET_ID, CUSTOMER_ID, GROOMER_ID);

        mvc.perform(post("/api/grooming/schedule")
                        .with(csrf())
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andExpect(status().isCreated());

        // 2) Same slot again -> 409 (DB exclusion constraint mapped to Conflict)
        mvc.perform(post("/api/grooming/schedule")
                        .with(csrf())
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andExpect(status().isConflict());

        // 3) Availability returns some slots (e.g., 08:00..17:00)
        var res = mvc.perform(get("/api/grooming/availability")
                        .param("groomerId", GROOMER_ID)
                        .param("day", "2025-09-15")
                        .param("slotMinutes", "30"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        assertThat(res.getResponse().getContentAsString()).contains("2025-09-15T"); // crude but effective smoke
    }

    @Test
    void unauthenticated_post_is_401_or_403() throws Exception {
        String body = """
      {"petId":"%s","customerId":"%s","groomerId":"%s",
       "scheduledAt":"2025-09-15T10:00:00Z","desiredMinutes":90,"service":"FULL_GROOM"}
    """.formatted(PET_ID, CUSTOMER_ID, GROOMER_ID);

        var res = mvc.perform(post("/api/grooming/schedule")
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andReturn();

        assertThat(res.getResponse().getStatus()).isIn(401, 403);
    }

    @WithMockUser(roles = "USER")
    @Test
    void wrong_role_is_403() throws Exception {
        String body = """
      {"petId":"%s","customerId":"%s","groomerId":"%s",
       "scheduledAt":"2025-09-15T10:00:00Z","desiredMinutes":90,"service":"FULL_GROOM"}
    """.formatted(PET_ID, CUSTOMER_ID, GROOMER_ID);

        mvc.perform(post("/api/grooming/schedule")
                        .with(csrf())
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andExpect(status().isForbidden());
    }
}
