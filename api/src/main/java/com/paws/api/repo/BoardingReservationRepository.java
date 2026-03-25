package com.paws.api.repo;

import com.paws.api.model.BoardingReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BoardingReservationRepository extends JpaRepository<BoardingReservation, String> {
    List<BoardingReservation> findByCustomerId(String customerId);
}
