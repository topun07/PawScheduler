package com.paws.api.controller;

import com.paws.api.dto.CreateVaccineRecordRequest;
import com.paws.api.model.Pet;
import com.paws.api.model.VaccineRecord;
import com.paws.api.repo.PetRepository;
import com.paws.api.repo.VaccineRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class VaccineRecordController {
    private final VaccineRecordRepository vax;
    private final PetRepository pets;

    public VaccineRecordController(VaccineRecordRepository vax, PetRepository pets) {
        this.vax = vax;
        this.pets = pets;
    }

    @GetMapping("/vax")
    public List<VaccineRecord> listAll() {
        return vax.findAll();
    }

    @GetMapping("/vax/{id}")
    public VaccineRecord get(@PathVariable UUID id) {
        return vax.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/pets/{petId}/vax")
    public List<VaccineRecord> byPet(@PathVariable UUID petId) {
        return vax.findByPet_Id(petId);
    }

    @PostMapping("/vax")
    @ResponseStatus(HttpStatus.CREATED)
    public VaccineRecord create(@Valid @RequestBody CreateVaccineRecordRequest req) {
        Pet pet = pets.findById(req.petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "petId not found"));

        VaccineRecord r = new VaccineRecord();
        r.setPet(pet);
        r.setVaccineType(req.vaccineType);
        r.setAdministeredOn(req.administeredOn);
        r.setExpiresOn(req.expiresOn);
        r.setClinic(req.clinic);
        r.setNotes(req.notes);
        return vax.save(r);
    }
}
