package com.paws.api.controller;

import com.paws.api.dto.CreateAppointmentRequest;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.GroomingAppointmentRepository;
import com.paws.api.repo.PetRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/grooming")
@CrossOrigin
public class GroomingAppointmentController {

    private final GroomingAppointmentRepository appointmentRepo;
    private final CustomerRepository customerRepo;
    private final PetRepository petRepo;

    public GroomingAppointmentController(GroomingAppointmentRepository appointmentRepo,
                                         CustomerRepository customerRepo,
                                         PetRepository petRepo) {
        this.appointmentRepo = appointmentRepo;
        this.customerRepo = customerRepo;
        this.petRepo = petRepo;
    }

    // CREATE
    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public GroomingAppointment create(@Valid @RequestBody CreateAppointmentRequest req) {
        // use getters on the DTO, not fields
        if (!customerRepo.existsById(req.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found");
        }
        if (!petRepo.existsById(req.getPetId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet not found");
        }

        GroomingAppointment a = new GroomingAppointment();
        a.setCustomerId(req.getCustomerId());
        a.setPetId(req.getPetId());
        if (req.getGroomerId() != null) a.setGroomerId(req.getGroomerId());
        a.setScheduledAt(req.getScheduledAt());
        a.setDesiredMinutes(req.getDesiredMinutes());
        a.setService(req.getService());
        if (req.getStatus() != null) a.setStatus(req.getStatus());
        a.setNotes(req.getNotes());

        return appointmentRepo.save(a);
    }

    // UPDATE (partial)
    @PutMapping("/appointments/{id}")
    public GroomingAppointment update(@PathVariable UUID id, @Valid @RequestBody CreateAppointmentRequest req) {
        GroomingAppointment a = appointmentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        if (req.getCustomerId() != null) {
            if (!customerRepo.existsById(req.getCustomerId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found");
            }
            a.setCustomerId(req.getCustomerId());
        }
        if (req.getPetId() != null) {
            if (!petRepo.existsById(req.getPetId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet not found");
            }
            a.setPetId(req.getPetId());
        }
        if (req.getGroomerId() != null) a.setGroomerId(req.getGroomerId());
        if (req.getScheduledAt() != null) a.setScheduledAt(req.getScheduledAt());
        if (req.getDesiredMinutes() != null) a.setDesiredMinutes(req.getDesiredMinutes());
        if (req.getService() != null) a.setService(req.getService());
        if (req.getStatus() != null) a.setStatus(req.getStatus());
        if (req.getNotes() != null) a.setNotes(req.getNotes());

        return appointmentRepo.saveAndFlush(a);
    }

    // READ – list by CUSTOMER
    @GetMapping(value = "/appointments", params = "customerId")
    public List<GroomingAppointment> byCustomer(@RequestParam UUID customerId) {
        return appointmentRepo.findByCustomerId(customerId); // <- not findByCustomer_Id
    }

    // READ – list by PET
    @GetMapping(value = "/appointments", params = "petId")
    public List<GroomingAppointment> byPet(@RequestParam UUID petId) {
        return appointmentRepo.findByPetId(petId); // <- not findByPet_Id
    }

    // (optional) READ – upcoming after a timestamp for a customer
    @GetMapping(value = "/appointments/upcoming", params = {"customerId", "after"})
    public List<GroomingAppointment> upcomingForCustomer(@RequestParam UUID customerId,
                                                         @RequestParam OffsetDateTime after) {
        return appointmentRepo.findByCustomerIdAndScheduledAtAfterOrderByScheduledAtAsc(customerId, after);
    }
}
