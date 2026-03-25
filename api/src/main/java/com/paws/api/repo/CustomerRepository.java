package com.paws.api.repo;

import com.paws.api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    @Query(value = "select exists (select 1 from customers where id = cast(:id as uuid))", nativeQuery = true)
    boolean existsByIdText(@Param("id") String id);
}
