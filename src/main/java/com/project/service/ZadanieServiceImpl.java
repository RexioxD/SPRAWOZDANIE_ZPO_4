package com.project.service;

import com.project.model.Zadanie;
import com.project.repository.ZadanieRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ZadanieServiceImpl implements ZadanieService {

    private static final Logger logger = LoggerFactory.getLogger(ZadanieServiceImpl.class);

    private final ZadanieRepository zadanieRepository;

    public ZadanieServiceImpl(ZadanieRepository zadanieRepository) {
        this.zadanieRepository = zadanieRepository;
    }

    @Override
    public Optional<Zadanie> getZadanie(Integer zadanieId) {
        logger.debug("Pobieranie zadania o id: {}", zadanieId);
        return zadanieRepository.findById(zadanieId);
    }

    @Override
    public Zadanie setZadanie(Zadanie zadanie) {
        if (zadanie.getZadanieId() == null) {
            logger.info("Tworzenie nowego zadania: {}", zadanie.getNazwa());
        } else {
            logger.info("Aktualizacja zadania o id: {}", zadanie.getZadanieId());
        }
        return zadanieRepository.save(zadanie);
    }

    @Override
    public void deleteZadanie(Integer zadanieId) {
        logger.info("Usuwanie zadania o id: {}", zadanieId);
        Zadanie zadanie = zadanieRepository.findById(zadanieId)
            .orElseThrow(() -> new EntityNotFoundException("Zadanie o id " + zadanieId + " nie istnieje"));
        zadanieRepository.delete(zadanie);
        logger.info("Usunięto zadanie o id: {}", zadanieId);
    }

    @Override
    public Page<Zadanie> getZadania(Pageable pageable) {
        logger.debug("Pobieranie zadań, strona: {}, rozmiar: {}", pageable.getPageNumber(), pageable.getPageSize());
        return zadanieRepository.findAll(pageable);
    }

    @Override
    public Page<Zadanie> getZadaniaByProjektId(Integer projektId, Pageable pageable) {
        logger.debug("Pobieranie zadań dla projektu o id: {}", projektId);
        return zadanieRepository.findByProjekt_ProjektId(projektId, pageable);
    }
}
