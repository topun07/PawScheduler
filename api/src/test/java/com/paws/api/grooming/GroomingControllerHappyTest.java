package com.paws.api.grooming;

import com.paws.api.config.GroomingAvailabilityProperties;
import com.paws.api.controller.GroomingController;
import com.paws.api.exception.ApiExceptionHandler;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.model.enums.AppointmentStatus;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.PetRepository;
import com.paws.api.service.AvailabilityService;
import com.paws.api.service.GroomingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GroomingController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({ ApiExceptionHandler.class, GroomingControllerHappyTest.TestConfig.class })
class GroomingControllerHappyTest {

    @Autowired MockMvc mvc;

    @MockBean GroomingService groomingService;
    @MockBean AvailabilityService availabilityService;
    @MockBean PetRepository petRepository;
    @MockBean CustomerRepository customerRepository;

    static class TestConfig {
        @Bean GroomingAvailabilityProperties availProps() { return new GroomingAvailabilityProperties(); }
    }

    @Test
    void schedule_returns201_with_body() throws Exception {
        UUID cust = UUID.randomUUID();
        UUID pet  = UUID.randomUUID();

        when(customerRepository.existsById(cust)).thenReturn(true);
        when(petRepository.existsById(pet)).thenReturn(true);

        GroomingAppointment saved = new GroomingAppointment();
        saved.setId(UUID.randomUUID());
        saved.setCustomerId(cust);
        saved.setPetId(pet);
        saved.setScheduledAt(OffsetDateTime.now().plusDays(1));
        saved.setDesiredMinutes(90);
        saved.setService(com.paws.api.model.enums.GroomingService.FULL_GROOM); // ← fully-qualified enum
        saved.setStatus(AppointmentStatus.SCHEDULED);
        when(groomingService.create(any())).thenReturn(saved);

        String body = """
      {
        "customerId":"%s",
        "petId":"%s",
        "scheduledAt":"%s",
        "desiredMinutes":90,
        "service":"full_groom",
        "notes":"happy path"
      }
    """.formatted(cust, pet, OffsetDateTime.now().plusDays(1).toString());

        mvc.perform(post("/api/grooming/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(cust.toString()))
                .andExpect(jsonPath("$.petId").value(pet.toString()))
                .andExpect(jsonPath("$.service").value("full_groom"));
    }
}
