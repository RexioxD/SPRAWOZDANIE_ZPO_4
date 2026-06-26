package com.project.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import com.project.model.Projekt;
import com.project.service.ProjektService;

@WebMvcTest(ProjektRestController.class)
@WithMockUser(username = "admin", password = "admin")
public class ProjektRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjektService mockProjektService;

    @Test
    @DisplayName("Powinien zwrócić projekt o wskazanym identyfikatorze")
    void getProjekt_whenValidId_returnsProjekt() throws Exception {
        // GIVEN
        Integer projektId = 1;
        Projekt expectedProjekt = createProjektTestowy(projektId, "Nazwa testowa");
        given(mockProjektService.getProjekt(projektId)).willReturn(Optional.of(expectedProjekt));

        // WHEN & THEN
        mockMvc.perform(get("/api/projekty/" + projektId))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Powinien zwrócić stronę z projektami")
    void getProjekty_whenAvailable_returnsPagedContent() throws Exception {
        // GIVEN
        Projekt projekt1 = createProjektTestowy(1, "Nazwa testowa 1");
        Projekt projekt2 = createProjektTestowy(2, "Nazwa testowa 2");
        Page<Projekt> expectedPage = new PageImpl<>(List.of(projekt1, projekt2));
        given(mockProjektService.getProjekty(any(Pageable.class))).willReturn(expectedPage);

        // WHEN & THEN
        mockMvc.perform(get("/api/projekty"))
                .andExpect(status().isOk());
    }

    // Metoda pomocnicza
    private Projekt createProjektTestowy(Integer id, String nazwa) {
     return Projekt.builder()
             .projektId(id)
             .nazwa(nazwa)
             .opis("Opis testowy")
             .dataOddania(java.time.LocalDateTime.of(2026, 6, 1, 0, 0))
             .build();
     }
}