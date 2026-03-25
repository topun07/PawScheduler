package com.paws.api.controller;

import com.paws.api.model.Groomer;
import com.paws.api.repo.GroomerRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groomers")
public class GroomerController {
    private final GroomerRepository repo;
    public GroomerController(GroomerRepository repo){ this.repo = repo; }

    @GetMapping
    public List<Groomer> list(){ return repo.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Groomer create(@Valid @RequestBody Groomer g){ return repo.save(g); }
}
