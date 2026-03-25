// src/test/java/com/paws/api/customer/CustomerControllerHappyTest.java
package com.paws.api.customer;

import com.paws.api.controller.CustomerController;
import com.paws.api.model.Customer;
import com.paws.api.repo.CustomerRepository;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerHappyTest {

    @Autowired MockMvc mvc;
    @MockBean CustomerRepository customerRepository;

    @Test
    void list_paged_returns200_with_content() throws Exception {
        Customer c1 = new Customer(); c1.setFirstName("Alex");  c1.setLastName("Kim");    c1.setEmail("alex@example.com");
        Customer c2 = new Customer(); c2.setFirstName("Jamie"); c2.setLastName("Rivera"); c2.setEmail("jamie@example.com");

        var page = new PageImpl<>(List.of(c1, c2), PageRequest.of(0, 2), 2);

        when(customerRepository.findAll(PageRequest.of(0, 2))).thenReturn(page);

        mvc.perform(get("/api/customers?page=0&size=2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].email").value("alex@example.com"));
    }
}
