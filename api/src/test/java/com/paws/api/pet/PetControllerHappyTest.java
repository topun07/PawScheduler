// src/test/java/com/paws/api/pet/PetControllerHappyTest.java
package com.paws.api.pet;

import com.paws.api.controller.PetController;
import com.paws.api.model.Pet;
import com.paws.api.repo.PetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PetController.class)
@AutoConfigureMockMvc(addFilters = false)
class PetControllerHappyTest {

    @Autowired MockMvc mvc;
    @MockBean PetRepository petRepository;

    @Test
    void list_paged_returns200_with_content() throws Exception {
        Pet p1 = new Pet(); p1.setId(UUID.randomUUID()); p1.setName("Buddy"); p1.setCustomerId(UUID.randomUUID());
        Pet p2 = new Pet(); p2.setId(UUID.randomUUID()); p2.setName("Luna");  p2.setCustomerId(UUID.randomUUID());

        var page = new PageImpl<>(List.of(p1, p2), PageRequest.of(0, 2), 2);

        when(petRepository.findAll(PageRequest.of(0, 2))).thenReturn(page);

        mvc.perform(get("/api/pets?page=0&size=2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Buddy"));
    }
}
