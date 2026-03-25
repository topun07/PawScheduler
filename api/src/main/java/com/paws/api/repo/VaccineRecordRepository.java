package com.paws.api.repo;

import com.paws.api.model.VaccineRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface VaccineRecordRepository extends JpaRepository<VaccineRecord, UUID> {

    // ✅ FIX: navigate through pet.id, not "petId"
    List<VaccineRecord> findByPet_Id(UUID petId);

    // ✅ FIX: same property navigation
    boolean existsByPet_IdAndVaccineTypeIgnoreCaseAndExpiresOnGreaterThanEqual(
            UUID petId, String vaccineType, LocalDate date
    );

    // ✅ FIX: same property navigation
    VaccineRecord findFirstByPet_IdAndVaccineTypeIgnoreCaseOrderByExpiresOnDesc(
            UUID petId, String vaccineType
    );
}
