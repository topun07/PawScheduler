package com.paws.api.controller;

import com.paws.api.model.GroomingAppointment;
import com.paws.api.model.Pet;
import com.paws.api.model.VaccineRecord;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.GroomingAppointmentRepository;
import com.paws.api.repo.PetRepository;
import com.paws.api.repo.VaccineRecordRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/customers/{customerId}/dashboard")
public class CustomerDashboardController {

    private final PetRepository petRepo;
    private final GroomingAppointmentRepository appointmentRepo;
    private final VaccineRecordRepository vaxRepo;
    private final CustomerRepository customerRepo;

    public CustomerDashboardController(PetRepository petRepo,
                                       GroomingAppointmentRepository appointmentRepository,
                                       VaccineRecordRepository vaxRepo, CustomerRepository customerRepo) {
        this.petRepo = petRepo;
        this.appointmentRepo = appointmentRepository;
        this.vaxRepo = vaxRepo;
        this.customerRepo = customerRepo;
    }

    // Pets owned by the customer
    @GetMapping("/pets")
    public List<Pet> pets(@PathVariable UUID customerId) {
        return petRepo.findByCustomerId(customerId); // Pet entity has customerId field
    }

    // Upcoming appointments (now -> future)
    @GetMapping("/appointments/upcoming")
    public List<GroomingAppointment> upcoming(@PathVariable UUID customerId) {
        OffsetDateTime now = OffsetDateTime.now();
        return appointmentRepo.findByCustomer_IdAndScheduledAtAfterOrderByScheduledAtAsc(customerId, now);
    }

    // Simple vaccine status per pet (Rabies current? latest expiresOn)
    @GetMapping("/vaccines/status")
    public List<Map<String, Object>> vaccineStatus(@PathVariable UUID customerId) {
        List<Pet> pets = petRepo.findByCustomerId(customerId);
        LocalDate today = LocalDate.now();

        List<Map<String, Object>> out = new ArrayList<>();
        for (Pet p : pets) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("petId", p.getId());
            row.put("petName", p.getName());

            boolean rabiesOk = vaxRepo
                    .existsByPet_IdAndVaccineTypeIgnoreCaseAndExpiresOnGreaterThanEqual(p.getId(), "RABIES", today);

            VaccineRecord latest = vaxRepo
                    .findFirstByPet_IdAndVaccineTypeIgnoreCaseOrderByExpiresOnDesc(p.getId(), "RABIES");


            out.add(row);
        }
        return out;
    }
}
