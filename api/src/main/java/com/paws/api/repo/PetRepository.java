package com.paws.api.repo;

import com.paws.api.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PetRepository extends JpaRepository<Pet, UUID> {
    @Query(value = "select exists (select 1 from pets where id = cast(:id as uuid))", nativeQuery = true)
    boolean existsByIdText(@Param("id") String id);
    Page<Pet> findByCustomerId(UUID customerId, Pageable pageable);

    List<Pet> findByCustomerId(UUID customerId);;
}
