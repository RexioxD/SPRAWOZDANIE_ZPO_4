package com.project.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.config.SecurityConfig;
import com.project.model.Projekt;
import com.project.service.ProjektService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjektRestController.class)
@Import(SecurityConfig.class)
class ProjektRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjektService projektService;

    @Test
    void getProjekt_whenExists_returns200() throws Exception {
        Projekt projekt = Projekt.builder()
            .projektId(1)
            .nazwa("Testowy projekt")
            .opis("Opis testowego projektu")
            .dataczasUtworzenia(LocalDateTime.now())
            .build();

        when(projektService.getProjekt(1)).thenReturn(Optional.of(projekt));

        mockMvc.perform(get("/api/projekty/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.projektId").value(1))
            .andExpect(jsonPath("$.nazwa").value("Testowy projekt"));
    }

    @Test
    void getProjekt_whenNotExists_returns404() throws Exception {
        when(projektService.getProjekt(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/projekty/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void getProjekty_withPagination_returns200() throws Exception {
        Page<Projekt> page = new PageImpl<>(List.of(
            Projekt.builder().projektId(1).nazwa("Projekt A").build()
        ), PageRequest.of(0, 10), 1);

        when(projektService.getProjekty(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/projekty")
                .param("page", "0")
                .param("size", "10")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].nazwa").value("Projekt A"));
    }

    @Test
    void getProjekty_withNazwa_returns200() throws Exception {
        Page<Projekt> page = new PageImpl<>(List.of(
            Projekt.builder().projektId(2).nazwa("Znaleziony projekt").build()
        ));

        when(projektService.searchByNazwa(eq("znajdz"), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/projekty")
                .param("nazwa", "znajdz")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].nazwa").value("Znaleziony projekt"));
    }

    @Test
    void createProjekt_returns201() throws Exception {
        Projekt input = Projekt.builder().nazwa("Nowy projekt").opis("Opis").build();
        Projekt created = Projekt.builder()
            .projektId(10)
            .nazwa("Nowy projekt")
            .opis("Opis")
            .dataczasUtworzenia(LocalDateTime.now())
            .build();

        when(projektService.setProjekt(any(Projekt.class))).thenReturn(created);

        mockMvc.perform(post("/api/projekty")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.projektId").value(10));
    }

    @Test
    void createProjekt_withInvalidData_returns400() throws Exception {
        Projekt input = Projekt.builder().nazwa("").build();

        mockMvc.perform(post("/api/projekty")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateProjekt_whenExists_returns200() throws Exception {
        Projekt existing = Projekt.builder().projektId(1).nazwa("Stary").build();
        Projekt update = Projekt.builder().nazwa("Nowy").opis("Zaktualizowany").build();
        Projekt saved = Projekt.builder().projektId(1).nazwa("Nowy").opis("Zaktualizowany").build();

        when(projektService.getProjekt(1)).thenReturn(Optional.of(existing));
        when(projektService.setProjekt(any(Projekt.class))).thenReturn(saved);

        mockMvc.perform(put("/api/projekty/1")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nazwa").value("Nowy"));
    }

    @Test
    void updateProjekt_whenNotExists_returns404() throws Exception {
        when(projektService.getProjekt(999)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/projekty/999")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Projekt.builder().nazwa("Poprawna nazwa").build())))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteProjekt_whenExists_returns200() throws Exception {
        when(projektService.getProjekt(1)).thenReturn(Optional.of(
            Projekt.builder().projektId(1).nazwa("Do usuniecia").build()));
        doNothing().when(projektService).deleteProjekt(1);

        mockMvc.perform(delete("/api/projekty/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk());
    }

    @Test
    void deleteProjekt_whenNotExists_returns404() throws Exception {
        when(projektService.getProjekt(999)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/projekty/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void requestWithoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/projekty"))
            .andExpect(status().isUnauthorized());
    }
}
