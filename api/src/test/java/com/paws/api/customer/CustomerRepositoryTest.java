// src/test/java/com/paws/api/customer/CustomerRepositoryTest.java
package com.paws.api.customer;

import com.paws.api.model.Customer;
import com.paws.api.repo.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository repository;

    private Customer newCustomer(String email) {
        Customer c = new Customer();
        c.setFirstName("Fido");
        c.setLastName("Owner");
        c.setEmail(email);
        c.setPhone("214-555-0100");
        c.setFirstTime(true);
        return c;
    }

    @Test
    void save_assignsUuid() {
        Customer saved = repository.save(newCustomer("alpha@example.com"));
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId()).isInstanceOf(UUID.class);
    }

    @Test
    void findById_returnsSaved() {
        Customer saved = repository.save(newCustomer("beta@example.com"));
        Optional<Customer> found = repository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("beta@example.com");
    }

    @Test
    void findAll_returnsMultiple() {
        repository.saveAll(List.of(
                newCustomer("c1@example.com"),
                newCustomer("c2@example.com"),
                newCustomer("c3@example.com")
        ));
        List<Customer> all = repository.findAll();
        assertThat(all.size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void deleteById_removesRow() {
        Customer saved = repository.save(newCustomer("delta@example.com"));
        UUID id = saved.getId();
        repository.deleteById(id);
        assertThat(repository.findById(id)).isEmpty();
    }

    @Test
    void update_fields() {
        Customer saved = repository.save(newCustomer("upd@example.com"));
        saved.setPhone("972-555-0123");
        saved.setFirstTime(false);
        Customer updated = repository.saveAndFlush(saved);

        assertThat(updated.getPhone()).isEqualTo("972-555-0123");
        assertThat(updated.isFirstTime()).isFalse();
    }

    @Test
    void _debug_printCustomersTableDefinition(@Autowired org.springframework.jdbc.core.JdbcTemplate jdbc) {
        System.out.println("=== H2 COLUMNS for CUSTOMERS ===");
        jdbc.query(
                "SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE " +
                        "FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_NAME = 'CUSTOMERS' " +
                        "ORDER BY ORDINAL_POSITION",
                rs -> {
                    System.out.printf("%s  DATA_TYPE=%s  len=%s  nullable=%s%n",
                            rs.getString("COLUMN_NAME"),
                            rs.getString("DATA_TYPE"),
                            rs.getString("CHARACTER_MAXIMUM_LENGTH"),
                            rs.getString("IS_NULLABLE")
                    );
                }
        );
    }

    @Test
    void uniqueEmail_enforced() {
        repository.save(newCustomer("unique@example.com"));
        var dupe = newCustomer("unique@example.com");
        assertThatThrownBy(() -> repository.saveAndFlush(dupe))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
