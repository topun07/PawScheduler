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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GroomingControllerSecurityTest extends PgOnlyIntegrationTest {

    @Autowired
    MockMvc mvc;

    private static final String CUSTOMER_ID = "11111111-1111-1111-1111-111111111111";
    private static final String PET_ID      = "02db1332-afb7-4391-81f0-bdf7f2d5b9f9";
    private static final String GROOMER_ID  = "22222222-2222-2222-2222-222222222222";

    // Ensure the appointments table exists in Postgres for ALL tests (VARCHAR for enums)
    @Sql(statements = {
            "CREATE TABLE IF NOT EXISTS grooming_appointments (" +
                    "  id UUID PRIMARY KEY," +
                    "  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()," +
                    "  customer_id UUID NOT NULL," +
                    "  desired_minutes INTEGER," +
                    "  groomer_id UUID," +
                    "  notes VARCHAR(200)," +
                    "  pet_id UUID NOT NULL," +
                    "  scheduled_at TIMESTAMPTZ NOT NULL," +
                    "  service VARCHAR(32) NOT NULL," +
                    "  status  VARCHAR(32) NOT NULL" +
                    ")",
            // Core seeds required by the service checks
            "INSERT INTO customers (id, first_name, last_name, email, first_time) " +
                    "VALUES ('" + CUSTOMER_ID + "'::uuid, 'Test', 'Customer', 'test.customer@example.com', TRUE) " +
                    "ON CONFLICT (id) DO NOTHING",

            "INSERT INTO pets (id, customer_id, name, created_at, weight_lbs) " +
                    "VALUES ('" + PET_ID + "'::uuid, '" + CUSTOMER_ID + "'::uuid, 'Fido', NOW(), 20.5) " +
                    "ON CONFLICT (id) DO NOTHING",

            // groomers.id is VARCHAR(64) in your schema; store UUID string as text
            "CREATE TABLE IF NOT EXISTS groomers (" +
                    "  id VARCHAR(64) PRIMARY KEY," +
                    "  name VARCHAR(120) NOT NULL," +
                    "  break_between_min INTEGER NOT NULL," +
                    "  max_concurrent INTEGER NOT NULL," +
                    "  work_start_hour INTEGER," +
                    "  work_end_hour INTEGER" +
                    ")",
            "INSERT INTO groomers (id, name, break_between_min, max_concurrent, work_start_hour, work_end_hour) " +
                    "VALUES ('" + GROOMER_ID + "', 'Jane Groomer', 10, 2, 8, 17) " +
                    "ON CONFLICT (id) DO NOTHING"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = {
            "TRUNCATE TABLE grooming_appointments",
            "DELETE FROM groomers",
            "DELETE FROM pets",
            "DELETE FROM customers"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @WithMockUser(username = "groomer1", roles = {"GROOMER"})
    @Test
    void createAppointment_asGroomer_withCsrf_returns201() throws Exception {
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

        var result = mvc.perform(post("/api/grooming/schedule")
                        .with(csrf())
                        .contentType("application/json")
                        .accept("application/json")
                        .content(body))
                .andDo(print())
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(201);
    }

    @Test
    void createAppointment_unauthenticated_returns401_or_403() throws Exception {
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

        var res = mvc.perform(post("/api/grooming/schedule")
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andReturn();

        assertThat(res.getResponse().getStatus()).isIn(401, 403);
    }

    @WithMockUser(roles = "USER")
    @Test
    void createAppointment_wrongRole_returns403() throws Exception {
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
                        .contentType("application/json")
                        .content(body)
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = "GROOMER")
    @Test
    void createAppointment_missingCsrf_returns403() throws Exception {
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
                        .contentType("application/json")
                        .content(body))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    // GET happy-path: seed a single appointment with a FIXED UUID (no gen_random_uuid)
    @Sql(statements = {
            "INSERT INTO grooming_appointments " +
                    "(id, created_at, customer_id, desired_minutes, groomer_id, notes, pet_id, scheduled_at, service, status) " +
                    "VALUES ('33333333-3333-3333-3333-333333333333'::uuid, NOW(), '" + CUSTOMER_ID + "'::uuid, 60, " +
                    "'" + GROOMER_ID + "'::uuid, NULL, '" + PET_ID + "'::uuid, '2025-09-15T11:00:00Z'::timestamptz, 'FULL_GROOM', 'SCHEDULED')"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @WithMockUser(roles = "GROOMER")
    @Test
    void listAppointments_asGroomer_returns200() throws Exception {
        mvc.perform(get("/api/grooming/appointments"))
                .andDo(print())
                .andExpect(status().isOk());
    }
}
