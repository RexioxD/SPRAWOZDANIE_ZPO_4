package com.project.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.config.SecurityConfig;
import com.project.model.Projekt;
import com.project.model.Zadanie;
import com.project.service.ZadanieService;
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

@WebMvcTest(ZadanieRestController.class)
@Import(SecurityConfig.class)
class ZadanieRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ZadanieService zadanieService;

    @Test
    void getZadanie_whenExists_returns200() throws Exception {
        Projekt projekt = Projekt.builder().projektId(1).nazwa("Projekt").build();
        Zadanie zadanie = Zadanie.builder()
            .zadanieId(1)
            .nazwa("Zadanie testowe")
            .kolejnosc(1)
            .opis("Opis zadania")
            .dataczasDodania(LocalDateTime.now())
            .projekt(projekt)
            .build();

        when(zadanieService.getZadanie(1)).thenReturn(Optional.of(zadanie));

        mockMvc.perform(get("/api/zadania/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.zadanieId").value(1))
            .andExpect(jsonPath("$.nazwa").value("Zadanie testowe"))
            .andExpect(jsonPath("$.projekt.projektId").value(1));
    }

    @Test
    void getZadanie_whenNotExists_returns404() throws Exception {
        when(zadanieService.getZadanie(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/zadania/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void getZadania_withPagination_returns200() throws Exception {
        Page<Zadanie> page = new PageImpl<>(List.of(
            Zadanie.builder().zadanieId(1).nazwa("Zadanie A").kolejnosc(1).build()
        ), PageRequest.of(0, 10), 1);

        when(zadanieService.getZadania(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/zadania")
                .param("page", "0")
                .param("size", "10")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].nazwa").value("Zadanie A"));
    }

    @Test
    void getZadania_byProjektId_returns200() throws Exception {
        Page<Zadanie> page = new PageImpl<>(List.of(
            Zadanie.builder().zadanieId(2).nazwa("Zadanie projektu 1").kolejnosc(1).build()
        ));

        when(zadanieService.getZadaniaByProjektId(eq(1), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/zadania")
                .param("projektId", "1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].nazwa").value("Zadanie projektu 1"));
    }

    @Test
    void createZadanie_returns201() throws Exception {
        Projekt projekt = Projekt.builder().projektId(1).build();
        Zadanie input = Zadanie.builder()
            .nazwa("Nowe zadanie")
            .kolejnosc(2)
            .opis("Opis nowego zadania")
            .projekt(projekt)
            .build();
        Zadanie created = Zadanie.builder()
            .zadanieId(10)
            .nazwa("Nowe zadanie")
            .kolejnosc(2)
            .opis("Opis nowego zadania")
            .dataczasDodania(LocalDateTime.now())
            .projekt(projekt)
            .build();

        when(zadanieService.setZadanie(any(Zadanie.class))).thenReturn(created);

        mockMvc.perform(post("/api/zadania")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.zadanieId").value(10));
    }

    @Test
    void createZadanie_withInvalidData_returns400() throws Exception {
        Zadanie input = Zadanie.builder().nazwa("").build();

        mockMvc.perform(post("/api/zadania")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateZadanie_whenExists_returns200() throws Exception {
        Projekt projekt = Projekt.builder().projektId(1).build();
        Zadanie existing = Zadanie.builder().zadanieId(1).nazwa("Stare").projekt(projekt).build();
        Zadanie update = Zadanie.builder().nazwa("Zaktualizowane").kolejnosc(3).projekt(projekt).build();
        Zadanie saved = Zadanie.builder().zadanieId(1).nazwa("Zaktualizowane").kolejnosc(3).projekt(projekt).build();

        when(zadanieService.getZadanie(1)).thenReturn(Optional.of(existing));
        when(zadanieService.setZadanie(any(Zadanie.class))).thenReturn(saved);

        mockMvc.perform(put("/api/zadania/1")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nazwa").value("Zaktualizowane"));
    }

    @Test
    void updateZadanie_whenNotExists_returns404() throws Exception {
        when(zadanieService.getZadanie(999)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/zadania/999")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    Zadanie.builder().nazwa("Poprawne zadanie").build())))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteZadanie_whenExists_returns200() throws Exception {
        when(zadanieService.getZadanie(1)).thenReturn(Optional.of(
            Zadanie.builder().zadanieId(1).nazwa("Do usuniecia").build()));
        doNothing().when(zadanieService).deleteZadanie(1);

        mockMvc.perform(delete("/api/zadania/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk());
    }

    @Test
    void deleteZadanie_whenNotExists_returns404() throws Exception {
        when(zadanieService.getZadanie(999)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/zadania/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void requestWithoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/zadania"))
            .andExpect(status().isUnauthorized());
    }
}
