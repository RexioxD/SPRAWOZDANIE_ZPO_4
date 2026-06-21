package com.project.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.config.SecurityConfig;
import com.project.model.Student;
import com.project.service.StudentService;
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

@WebMvcTest(StudentRestController.class)
@Import(SecurityConfig.class)
class StudentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @Test
    void getStudent_whenExists_returns200() throws Exception {
        Student student = Student.builder()
            .studentId(1)
            .imie("Jan")
            .nazwisko("Kowalski")
            .nrIndeksu("123456")
            .email("jan@test.pl")
            .stacjonarny(true)
            .build();

        when(studentService.getStudent(1)).thenReturn(Optional.of(student));

        mockMvc.perform(get("/api/studenci/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentId").value(1))
            .andExpect(jsonPath("$.imie").value("Jan"))
            .andExpect(jsonPath("$.nazwisko").value("Kowalski"));
    }

    @Test
    void getStudent_whenNotExists_returns404() throws Exception {
        when(studentService.getStudent(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/studenci/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void getStudenci_withPagination_returns200() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(
            Student.builder().studentId(1).imie("Anna").nazwisko("Nowak").nrIndeksu("78901").build()
        ), PageRequest.of(0, 10), 1);

        when(studentService.getStudenci(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/studenci")
                .param("page", "0")
                .param("size", "10")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].imie").value("Anna"));
    }

    @Test
    void getStudenci_byNrIndeksu_returns200() throws Exception {
        Student student = Student.builder()
            .studentId(2).imie("Piotr").nazwisko("Zielinski").nrIndeksu("55555").build();

        when(studentService.getStudentByNrIndeksu("55555")).thenReturn(Optional.of(student));

        mockMvc.perform(get("/api/studenci")
                .param("nrIndeksu", "55555")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.imie").value("Piotr"));
    }

    @Test
    void getStudenci_byNrIndeksu_whenNotExists_returns404() throws Exception {
        when(studentService.getStudentByNrIndeksu("00000")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/studenci")
                .param("nrIndeksu", "00000")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void getStudenci_byNazwisko_returns200() throws Exception {
        List<Student> students = List.of(
            Student.builder().studentId(3).imie("Kasia").nazwisko("Kowalska").nrIndeksu("111").build()
        );

        when(studentService.getStudenciByNazwisko("Kow")).thenReturn(students);

        mockMvc.perform(get("/api/studenci")
                .param("nazwisko", "Kow")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nazwisko").value("Kowalska"));
    }

    @Test
    void createStudent_returns201() throws Exception {
        Student input = Student.builder()
            .imie("Nowy").nazwisko("Student").nrIndeksu("99999").email("s@test.pl").stacjonarny(true).build();
        Student created = Student.builder()
            .studentId(5).imie("Nowy").nazwisko("Student").nrIndeksu("99999").email("s@test.pl").stacjonarny(true).build();

        when(studentService.setStudent(any(Student.class))).thenReturn(created);

        mockMvc.perform(post("/api/studenci")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.studentId").value(5));
    }

    @Test
    void createStudent_withInvalidData_returns400() throws Exception {
        Student input = Student.builder().imie("").nazwisko("").nrIndeksu("").build();

        mockMvc.perform(post("/api/studenci")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateStudent_whenExists_returns200() throws Exception {
        Student existing = Student.builder().studentId(1).imie("Stary").nazwisko("Kowal").nrIndeksu("111111").build();
        Student update = Student.builder().imie("Nowy").nazwisko("Kowal").nrIndeksu("111111").stacjonarny(true).build();
        Student saved = Student.builder().studentId(1).imie("Nowy").nazwisko("Kowal").nrIndeksu("111111").stacjonarny(true).build();

        when(studentService.getStudent(1)).thenReturn(Optional.of(existing));
        when(studentService.setStudent(any(Student.class))).thenReturn(saved);

        mockMvc.perform(put("/api/studenci/1")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.imie").value("Nowy"));
    }

    @Test
    void updateStudent_whenNotExists_returns404() throws Exception {
        when(studentService.getStudent(999)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/studenci/999")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    Student.builder().imie("Janek").nazwisko("Kowalski").nrIndeksu("123456").build())))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudent_whenExists_returns200() throws Exception {
        when(studentService.getStudent(1)).thenReturn(Optional.of(
            Student.builder().studentId(1).imie("A").nazwisko("B").nrIndeksu("C").build()));
        doNothing().when(studentService).deleteStudent(1);

        mockMvc.perform(delete("/api/studenci/1")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isOk());
    }

    @Test
    void deleteStudent_whenNotExists_returns404() throws Exception {
        when(studentService.getStudent(999)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/studenci/999")
                .with(httpBasic("admin", "admin")))
            .andExpect(status().isNotFound());
    }

    @Test
    void requestWithoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/studenci"))
            .andExpect(status().isUnauthorized());
    }
}
