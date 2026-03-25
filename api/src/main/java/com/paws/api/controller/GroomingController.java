package com.paws.api.controller;

import com.paws.api.dto.CreateAppointmentRequest;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.PetRepository;
import com.paws.api.service.AvailabilityService;
import com.paws.api.service.GroomingService;
import jakarta.validation.Valid;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.time.*;
import java.util.*;
import com.paws.api.config.GroomingAvailabilityProperties;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/grooming")
@CrossOrigin
public class GroomingController {

    private final GroomingService groomingService;
    private final PetRepository petRepo;
    private final CustomerRepository customerRepo;
    private final AvailabilityService availabilityService;
    private final GroomingAvailabilityProperties availProps;

    // ✅ Single constructor injects & ASSIGNS all final fields
    public GroomingController(GroomingService groomingService,
                              AvailabilityService availabilityService,
                              PetRepository petRepo,
                              CustomerRepository customerRepo,
                              GroomingAvailabilityProperties availProps) {
        this.groomingService = groomingService;
        this.availabilityService = availabilityService;
        this.petRepo = petRepo;
        this.customerRepo = customerRepo;
        this.availProps = availProps;
    }

    // ---- CREATE (unique path, no collision with GroomingAppointmentController) ----
    @PreAuthorize("hasRole('GROOMER')")
    @PostMapping("/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public GroomingAppointment create(@Valid @RequestBody CreateAppointmentRequest req) {
        UUID customerId = parseUuid(req.getCustomerId());
        UUID petId = parseUuid(req.getPetId());

        boolean customerExists = safeExistsCustomer(customerId, String.valueOf(req.getCustomerId()));
        boolean petExists = safeExistsPet(petId, String.valueOf(req.getPetId()));

        if (!customerExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found");
        }
        if (!petExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet not found");
        }

        return groomingService.create(req);
    }

    // ---- READ ----
    @GetMapping("/appointments/{id}")
    public GroomingAppointment get(@PathVariable UUID id) {
        return groomingService.get(id);
    }

    @GetMapping("/customers/{customerId}/appointments/upcoming")
    public List<GroomingAppointment> upcomingForCustomer(@PathVariable UUID customerId) {
        return groomingService.listUpcomingForCustomer(customerId, OffsetDateTime.now());
    }

    // ---- UPDATE/STATUS ----
    @PostMapping("/appointments/{id}/reschedule")
    public GroomingAppointment reschedule(@PathVariable UUID id,
                                          @RequestParam
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                          OffsetDateTime newStart) {
        return groomingService.reschedule(id, newStart);
    }

    @PostMapping("/appointments/{id}/status")
    public GroomingAppointment setStatus(@PathVariable UUID id,
                                         @RequestParam String status) {
        return groomingService.updateStatus(id, status);
    }

    @PostMapping("/appointments/{id}/complete")
    public GroomingAppointment complete(@PathVariable UUID id) {
        return groomingService.complete(id);
    }


    @PostMapping("/appointments/{id}/cancel")
    public GroomingAppointment cancel(@PathVariable UUID id,
                                      @RequestParam(required = false) UUID groomerId) {
        return groomingService.cancel(id, groomerId);
    }

    @GetMapping("/appointments")
    public Page<GroomingAppointment> listAll(
            @ParameterObject
            @PageableDefault(sort = "scheduledAt", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable
    ) {
        return groomingService.listAll(pageable);
    }

    @GetMapping("/customers/{customerId}/appointments")
    public Page<GroomingAppointment> byCustomer(
            @PathVariable UUID customerId,
            @ParameterObject
            @PageableDefault(sort = "scheduledAt", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable
    ) {
        return groomingService.listByCustomer(customerId, pageable);
    }

    @GetMapping("/pets/{petId}/appointments")
    public Page<GroomingAppointment> byPet(
            @PathVariable UUID petId,
            @ParameterObject
            @PageableDefault(sort = "scheduledAt", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable
    ) {
        return groomingService.listByPet(petId, pageable);
    }

    @GetMapping("/appointments/range")
    public Page<GroomingAppointment> byRange(
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) OffsetDateTime start,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) OffsetDateTime end,
            @ParameterObject
            @PageableDefault(sort = "scheduledAt", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable
    ) {
        return groomingService.listByRange(start, end, pageable);
    }

    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('GROOMER','ADMIN','RECEPTIONIST')")
    public List<OffsetDateTime> availability(
            @RequestParam UUID groomerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day,
            @RequestParam(defaultValue = "30") int slotMinutes
    ) {
        return availabilityService.slotsForDay(groomerId, day, slotMinutes);
    }

    private boolean safeExistsCustomer(UUID uuid, String raw) {
        try {
            return customerRepo.existsById(uuid);
        } catch (DataAccessException ex) {
            if (isUuidVsVarchar(ex)) {
                return customerRepo.existsByIdText(raw);
            }
            throw ex;
        }
    }
    private boolean safeExistsPet(UUID uuid, String raw) {
        try {
            return petRepo.existsById(uuid);
        } catch (DataAccessException ex) {
            if (isUuidVsVarchar(ex)) {
                return petRepo.existsByIdText(raw);
            }
            throw ex;
        }
    }

    private static boolean isUuidVsVarchar(Throwable ex) {
        Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
        if (root instanceof SQLException sql) {
            // Postgres: 42883 = undefined function/operator
            String state = sql.getSQLState();
            if ("42883".equals(state)) return true;
        }
        String msg = (root != null ? root.getMessage() : null);
        return msg != null && msg.contains("operator does not exist: uuid = character varying");
    }

    private static UUID parseUuid(Object value) {
        if (value instanceof UUID u) return u;
        if (value == null) throw new IllegalArgumentException("UUID value is null");
        return UUID.fromString(String.valueOf(value));
    }
}