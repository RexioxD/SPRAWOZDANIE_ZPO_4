package com.project.service;

import com.project.model.Projekt;
import com.project.model.Zadanie;
import com.project.repository.ProjektRepository;
import com.project.repository.ZadanieRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProjektServiceImpl implements ProjektService {

    private static final Logger logger = LoggerFactory.getLogger(ProjektServiceImpl.class);

    private final ProjektRepository projektRepository;
    private final ZadanieRepository zadanieRepository;

    public ProjektServiceImpl(ProjektRepository projektRepository, ZadanieRepository zadanieRepository) {
        this.projektRepository = projektRepository;
        this.zadanieRepository = zadanieRepository;
    }

    @Override
    public Optional<Projekt> getProjekt(Integer projektId) {
        logger.debug("Pobieranie projektu o id: {}", projektId);
        return projektRepository.findById(projektId);
    }

    @Override
    public Projekt setProjekt(Projekt projekt) {
        if (projekt.getProjektId() == null) {
            logger.info("Tworzenie nowego projektu: {}", projekt.getNazwa());
        } else {
            logger.info("Aktualizacja projektu o id: {}", projekt.getProjektId());
        }
        return projektRepository.save(projekt);
    }

    @Override
    @Transactional
    public void deleteProjekt(Integer projektId) {
        logger.info("Usuwanie projektu o id: {}", projektId);
        Projekt projekt = projektRepository.findById(projektId)
            .orElseThrow(() -> new EntityNotFoundException("Projekt o id " + projektId + " nie istnieje"));

        zadanieRepository.findByProjekt_ProjektId(projektId, Pageable.unpaged())
            .forEach(zadanieRepository::delete);

        projektRepository.delete(projekt);
        logger.info("Usunięto projekt o id: {} wraz z zadaniami", projektId);
    }

    @Override
    public Page<Projekt> getProjekty(Pageable pageable) {
        logger.debug("Pobieranie projektów, strona: {}, rozmiar: {}", pageable.getPageNumber(), pageable.getPageSize());
        return projektRepository.findAll(pageable);
    }

    @Override
    public Page<Projekt> searchByNazwa(String nazwa, Pageable pageable) {
        logger.debug("Wyszukiwanie projektów po nazwie: {}", nazwa);
        return projektRepository.findByNazwaContainingIgnoreCase(nazwa, pageable);
    }
}
