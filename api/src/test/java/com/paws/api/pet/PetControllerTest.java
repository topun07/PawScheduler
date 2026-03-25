package com.paws.api.pet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paws.api.PawsApplication;
import com.paws.api.model.Customer;
import com.paws.api.model.Pet;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-context MVC test: uses H2 (test profile) and real Spring MVC.
 * Avoids @WebMvcTest JPA wiring pitfalls in this project.
 */
@SpringBootTest(classes = PawsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false) // disable security filters if Spring Security is on classpath
@ActiveProfiles("test")
class PetControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private PetRepository petRepository;
    @Autowired private CustomerRepository customerRepository;

    @BeforeEach
    void clean() {
        petRepository.deleteAll();
        customerRepository.deleteAll();
    }

    private Customer seedCustomer() {
        Customer c = new Customer();
        // assign UUID to avoid H2 generator quirks in tests
        ReflectionTestUtils.setField(c, "id", UUID.randomUUID());
        c.setFirstName("Alex");
        c.setLastName("Kim");
        c.setEmail("alex+" + UUID.randomUUID() + "@example.com");
        c.setPhone("555-1111");
        c.setFirstTime(true);
        return customerRepository.save(c);
    }

    @Test
    void create_returns201_and_body() throws Exception {
        var owner = seedCustomer();

        var body = """
      {
        "customerId": "%s",
        "name": "Buddy",
        "breed": "Labrador",
        "weightLbs": 55.0,
        "birthdate": "2020-01-15",
        "notes": "Good pup"
      }
      """.formatted(owner.getId());

        mvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Buddy"))
                .andExpect(jsonPath("$.customerId").value(owner.getId().toString()));
    }

    @Test
    void byCustomer_returnsOwnerPets() throws Exception {
        var owner = seedCustomer();
        var other = seedCustomer();

        Pet p1 = new Pet();
        ReflectionTestUtils.setField(p1, "id", UUID.randomUUID());
        p1.setCustomerId(owner.getId());
        p1.setName("Bailey");
        p1.setBreed("Mix");
        p1.setWeightLbs(40.0);
        p1.setBirthdate(LocalDate.of(2020, 1, 1));
        petRepository.save(p1);

        Pet p2 = new Pet();
        ReflectionTestUtils.setField(p2, "id", UUID.randomUUID());
        p2.setCustomerId(owner.getId());
        p2.setName("Charlie");
        p2.setBreed("Mix");
        p2.setWeightLbs(42.0);
        p2.setBirthdate(LocalDate.of(2021, 2, 2));
        petRepository.save(p2);

        Pet p3 = new Pet();
        ReflectionTestUtils.setField(p3, "id", UUID.randomUUID());
        p3.setCustomerId(other.getId());
        p3.setName("Max");
        petRepository.save(p3);

        mvc.perform(get("/api/pets").param("customerId", owner.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bailey"))
                .andExpect(jsonPath("$[1].name").value("Charlie"));
    }

    @Test
    void update_returns200_and_updates_fields() throws Exception {
        var owner = seedCustomer();

        Pet saved = new Pet();
        ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());
        saved.setCustomerId(owner.getId());
        saved.setName("Rocky");
        saved.setBreed("Boxer");
        saved.setWeightLbs(50.0);
        saved.setBirthdate(LocalDate.of(2020, 3, 3));
        saved = petRepository.save(saved);

        var patch = """
      {
        "name": "Rocky II",
        "weightLbs": 57.5
      }
      """;

        mvc.perform(put("/api/pets/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patch))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rocky II"))
                .andExpect(jsonPath("$.weightLbs").value(57.5));

        assertThat(petRepository.findById(saved.getId()))
                .get()
                .extracting(Pet::getName)
                .isEqualTo("Rocky II");
    }

    @Test
    void create_missingCustomerId_returns400() throws Exception {
        String body = """
    {"name":"Buddy","breed":"Lab","weightLbs":55.0,"birthdate":"2020-01-15"}
  """;
        mvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validation.customerId").value("customerId is required"));
    }

    @Test
    void create_blankName_returns400() throws Exception {
        var owner = seedCustomer();
        String body = """
    {"customerId":"%s","name":"  ","breed":"Lab"}
  """.formatted(owner.getId());
        mvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validation.name").value("name is required"));
    }

}
