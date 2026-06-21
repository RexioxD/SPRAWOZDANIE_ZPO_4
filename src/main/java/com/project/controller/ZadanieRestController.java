package com.project.controller;

import com.project.model.Zadanie;
import com.project.service.ZadanieService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/zadania")
public class ZadanieRestController {

    private static final Logger logger = LoggerFactory.getLogger(ZadanieRestController.class);

    private final ZadanieService zadanieService;

    public ZadanieRestController(ZadanieService zadanieService) {
        this.zadanieService = zadanieService;
    }

    @GetMapping("/{zadanieId}")
    public ResponseEntity<Zadanie> getZadanie(@PathVariable Integer zadanieId) {
        logger.info("GET /api/zadania/{}", zadanieId);
        return zadanieService.getZadanie(zadanieId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Zadanie>> getZadania(
            @RequestParam(required = false) Integer projektId,
            Pageable pageable) {
        logger.info("GET /api/zadania, page: {}, size: {}, projektId: {}",
            pageable.getPageNumber(), pageable.getPageSize(), projektId);

        Page<Zadanie> zadania;
        if (projektId != null) {
            zadania = zadanieService.getZadaniaByProjektId(projektId, pageable);
        } else {
            zadania = zadanieService.getZadania(pageable);
        }
        return ResponseEntity.ok(zadania);
    }

    @PostMapping
    public ResponseEntity<Zadanie> createZadanie(@Valid @RequestBody Zadanie zadanie) {
        logger.info("POST /api/zadania - tworzenie zadania: {}", zadanie.getNazwa());
        Zadanie created = zadanieService.setZadanie(zadanie);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{zadanieId}")
            .buildAndExpand(created.getZadanieId())
            .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{zadanieId}")
    public ResponseEntity<Zadanie> updateZadanie(@PathVariable Integer zadanieId,
                                                   @Valid @RequestBody Zadanie zadanie) {
        logger.info("PUT /api/zadania/{}", zadanieId);
        return zadanieService.getZadanie(zadanieId)
            .map(existing -> {
                zadanie.setZadanieId(zadanieId);
                Zadanie updated = zadanieService.setZadanie(zadanie);
                return ResponseEntity.ok(updated);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{zadanieId}")
    public ResponseEntity<Void> deleteZadanie(@PathVariable Integer zadanieId) {
        logger.info("DELETE /api/zadania/{}", zadanieId);
        return zadanieService.getZadanie(zadanieId)
            .map(existing -> {
                zadanieService.deleteZadanie(zadanieId);
                return ResponseEntity.ok().<Void>build();
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
