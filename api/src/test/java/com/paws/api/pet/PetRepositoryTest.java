package com.paws.api.pet;

import com.paws.api.model.Pet;
import com.paws.api.repo.PetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

class PetRepositoryTest {

    @Autowired
    private PetRepository repository;

    // Helper: build a fully-populated Pet that satisfies @NotNull/@NotBlank columns
    private Pet newPet(String name, UUID customerId) {
        Pet p = new Pet();

        // Avoid generator quirks with H2: assign the UUID explicitly for tests
        ReflectionTestUtils.setField(p, "id", UUID.randomUUID());

        // Set required/logical fields (adjust if your entity has different constraints)
        p.setName(name); // likely @NotBlank on name
        p.setBreed("Labrador");
        p.setWeightLbs(55.0);
        p.setBirthdate(LocalDate.of(2020, 1, 15));
        p.setNotes("Good pup");
        p.setCreatedAt(OffsetDateTime.now());
        p.setCustomerId(customerId);

        return p;
    }

    @Test
    void save_assignsUuid() {
        UUID owner = UUID.randomUUID();
        Pet saved = repository.save(newPet("Buddy", owner));
        assertThat(saved.getId()).isNotNull();
    }

    @Test
    void findById_returnsSaved() {
        UUID owner = UUID.randomUUID();
        Pet saved = repository.save(newPet("Luna", owner));
        assertThat(repository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Pet::getName)
                .isEqualTo("Luna");
    }

    @Test
    void findAll_returnsMultiple() {
        UUID owner = UUID.randomUUID();
        repository.saveAll(List.of(
                newPet("Rex", owner),
                newPet("Milo", owner),
                newPet("Zoey", owner)
        ));
        assertThat(repository.findAll().size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void update_fields() {
        UUID owner = UUID.randomUUID();
        Pet saved = repository.save(newPet("Rocky", owner));
        saved.setName("Rocky II");
        saved.setWeightLbs(57.5);
        Pet updated = repository.saveAndFlush(saved);

        assertThat(updated.getName()).isEqualTo("Rocky II");
        assertThat(updated.getWeightLbs()).isEqualTo(57.5);
    }

    @Test
    void deleteById_removesRow() {
        UUID owner = UUID.randomUUID();
        Pet saved = repository.save(newPet("Bella", owner));
        UUID id = saved.getId();
        repository.deleteById(id);
        assertThat(repository.findById(id)).isEmpty();
    }

    @Test
    void findByCustomerId_returnsOnlyOwnersPets() {
        UUID ownerA = UUID.randomUUID();
        UUID ownerB = UUID.randomUUID();

        repository.saveAll(List.of(
                newPet("Bailey", ownerA),
                newPet("Charlie", ownerA),
                newPet("Max", ownerB)
        ));

        List<Pet> petsA = repository.findByCustomerId(ownerA);
        List<Pet> petsB = repository.findByCustomerId(ownerB);

        assertThat(petsA)
                .extracting(Pet::getName)
                .containsExactlyInAnyOrder("Bailey", "Charlie");

        assertThat(petsB)
                .extracting(Pet::getName)
                .containsExactly("Max");
    }
}
