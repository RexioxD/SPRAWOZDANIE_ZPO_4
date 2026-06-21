package com.project.controller;

import com.project.model.Student;
import com.project.service.StudentService;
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
import java.util.List;

@RestController
@RequestMapping("/api/studenci")
public class StudentRestController {

    private static final Logger logger = LoggerFactory.getLogger(StudentRestController.class);

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<Student> getStudent(@PathVariable Integer studentId) {
        logger.info("GET /api/studenci/{}", studentId);
        return studentService.getStudent(studentId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<?> getStudenci(
            @RequestParam(required = false) String nrIndeksu,
            @RequestParam(required = false) String nazwisko,
            Pageable pageable) {
        logger.info("GET /api/studenci, page: {}, size: {}, nrIndeksu: {}, nazwisko: {}",
            pageable.getPageNumber(), pageable.getPageSize(), nrIndeksu, nazwisko);

        if (nrIndeksu != null && !nrIndeksu.isBlank()) {
            return studentService.getStudentByNrIndeksu(nrIndeksu)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        }

        if (nazwisko != null && !nazwisko.isBlank()) {
            List<Student> studenci = studentService.getStudenciByNazwisko(nazwisko);
            return ResponseEntity.ok(studenci);
        }

        Page<Student> studenci = studentService.getStudenci(pageable);
        return ResponseEntity.ok(studenci);
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        logger.info("POST /api/studenci - tworzenie studenta: {} {}", student.getImie(), student.getNazwisko());
        Student created = studentService.setStudent(student);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{studentId}")
            .buildAndExpand(created.getStudentId())
            .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{studentId}")
    public ResponseEntity<Student> updateStudent(@PathVariable Integer studentId,
                                                   @Valid @RequestBody Student student) {
        logger.info("PUT /api/studenci/{}", studentId);
        return studentService.getStudent(studentId)
            .map(existing -> {
                student.setStudentId(studentId);
                Student updated = studentService.setStudent(student);
                return ResponseEntity.ok(updated);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer studentId) {
        logger.info("DELETE /api/studenci/{}", studentId);
        return studentService.getStudent(studentId)
            .map(existing -> {
                studentService.deleteStudent(studentId);
                return ResponseEntity.ok().<Void>build();
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
