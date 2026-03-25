package com.paws.api.repo;

import com.paws.api.model.Groomer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface GroomerRepository extends JpaRepository<Groomer, UUID> {}
