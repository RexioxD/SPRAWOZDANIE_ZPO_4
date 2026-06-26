package com.project.service;

import com.project.model.Projekt;
import com.project.repository.ProjektRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class ProjektServiceTest {

    @Mock
    private ProjektRepository mockProjektRepository;

    @InjectMocks
    private ProjektServiceImpl projektService;

    @Test
    void getProjekty_whenAvailable_returnsPagedContent() {
        // GIVEN
        Pageable pageable = PageRequest.of(0, 10);
        Projekt projekt1 = createProjektTestowy(1, "Nazwa testowa 1");
        Projekt projekt2 = createProjektTestowy(2, "Nazwa testowa 2");
        Page<Projekt> expectedPage = new PageImpl<>(List.of(projekt1, projekt2));

        given(mockProjektRepository.findAll(pageable)).willReturn(expectedPage);

        // WHEN
        Page<Projekt> actualPage = projektService.getProjekty(pageable);

        // THEN
        assertThat(actualPage).isEqualTo(expectedPage);
    }

    // Metoda pomocnicza
    private Projekt createProjektTestowy(Integer id, String nazwa) {
        return Projekt.builder()
                .projektId(id)
                .nazwa(nazwa)
                .opis("Opis testowy")
                .dataOddania(java.time.LocalDateTime.of(2026, 6, 1, 0, 0)).build();
    }
}