package com.paws.api.grooming;

import com.paws.api.controller.GroomingController;
import com.paws.api.exception.ApiExceptionHandler;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.PetRepository;
import com.paws.api.service.GroomingService;
import com.paws.api.service.AvailabilityService;
import com.paws.api.config.GroomingAvailabilityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GroomingControllerNegativeTest {

    private MockMvc mvc;

    // Mocks for collaborators actually used in these tests
    @Mock GroomingService groomingService;
    @Mock AvailabilityService availabilityService;
    @Mock CustomerRepository customerRepository;
    @Mock PetRepository petRepository;

    // Real properties bean – avoid mocking (Byte Buddy issue on Java 24)
    private GroomingAvailabilityProperties availProps;

    @BeforeEach
    void setup() {
        availProps = new GroomingAvailabilityProperties(); // defaults are fine

        var controller = new GroomingController(
                groomingService,
                availabilityService,
                petRepository,
                customerRepository,
                availProps
        );

        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        this.mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void create_missingCustomerId_returns400() throws Exception {
        String body = """
      {
        "petId": "%s",
        "scheduledAt": "2025-09-05T15:00:00Z",
        "desiredMinutes": 90,
        "service": "full_groom"
      }
    """.formatted(UUID.randomUUID());

        mvc.perform(post("/api/grooming/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_unknownCustomer_returns400() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID petId = UUID.randomUUID();

        when(customerRepository.existsById(customerId)).thenReturn(false);

        String body = """
      {
        "customerId": "%s",
        "petId": "%s",
        "scheduledAt": "2025-09-05T15:00:00Z",
        "desiredMinutes": 90,
        "service": "full_groom"
      }
    """.formatted(customerId, petId);

        mvc.perform(post("/api/grooming/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_overlap_returns409() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID petId = UUID.randomUUID();

        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(petRepository.existsById(petId)).thenReturn(true);
        when(groomingService.create(any()))
                .thenThrow(new ResponseStatusException(CONFLICT, "Overlapping appointment for groomer"));

        String body = """
      {
        "customerId": "%s",
        "petId": "%s",
        "scheduledAt": "%s",
        "desiredMinutes": 90,
        "service": "full_groom"
      }
    """.formatted(customerId, petId, OffsetDateTime.now().plusDays(1).toString());

        mvc.perform(post("/api/grooming/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }
}
