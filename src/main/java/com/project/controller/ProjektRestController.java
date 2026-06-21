package com.project.controller;

import com.project.model.Projekt;
import com.project.service.ProjektService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/projekty")
public class ProjektRestController {

    private static final Logger logger = LoggerFactory.getLogger(ProjektRestController.class);

    private final ProjektService projektService;

    public ProjektRestController(ProjektService projektService) {
        this.projektService = projektService;
    }

    @GetMapping("/{projektId}")
    public ResponseEntity<Projekt> getProjekt(@PathVariable Integer projektId) {
        logger.info("GET /api/projekty/{}", projektId);
        return projektService.getProjekt(projektId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Projekt>> getProjekty(
            @RequestParam(required = false) String nazwa,
            Pageable pageable) {
        logger.info("GET /api/projekty, page: {}, size: {}, nazwa: {}",
            pageable.getPageNumber(), pageable.getPageSize(), nazwa);

        Page<Projekt> projekty;
        if (nazwa != null && !nazwa.isBlank()) {
            projekty = projektService.searchByNazwa(nazwa, pageable);
        } else {
            projekty = projektService.getProjekty(pageable);
        }
        return ResponseEntity.ok(projekty);
    }

    @PostMapping
    public ResponseEntity<Projekt> createProjekt(@Valid @RequestBody Projekt projekt) {
        logger.info("POST /api/projekty - tworzenie projektu: {}", projekt.getNazwa());
        Projekt created = projektService.setProjekt(projekt);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{projektId}")
            .buildAndExpand(created.getProjektId())
            .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{projektId}")
    public ResponseEntity<Projekt> updateProjekt(@PathVariable Integer projektId,
                                                   @Valid @RequestBody Projekt projekt) {
        logger.info("PUT /api/projekty/{}", projektId);
        return projektService.getProjekt(projektId)
            .map(existing -> {
                projekt.setProjektId(projektId);
                Projekt updated = projektService.setProjekt(projekt);
                return ResponseEntity.ok(updated);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{projektId}")
    public ResponseEntity<Void> deleteProjekt(@PathVariable Integer projektId) {
        logger.info("DELETE /api/projekty/{}", projektId);
        return projektService.getProjekt(projektId)
            .map(existing -> {
                projektService.deleteProjekt(projektId);
                return ResponseEntity.ok().<Void>build();
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
