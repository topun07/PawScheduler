package com.paws.api.controller;

import com.paws.api.model.Pet;
import com.paws.api.repo.PetRepository;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetRepository petRepository;

    public PetController(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    @GetMapping
    public Page<Pet> list(
            @ParameterObject
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable) {
        return petRepository.findAll(pageable);
    }

    @GetMapping(params = "customerId")
    public Page<Pet> byCustomerPaged(
            @RequestParam UUID customerId,
            @ParameterObject
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC, size = 20)
            Pageable pageable) {
        return petRepository.findByCustomerId(customerId, pageable);
    }
}
