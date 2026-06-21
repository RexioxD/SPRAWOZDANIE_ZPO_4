package com.project.service;

import com.project.model.Student;
import com.project.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Optional<Student> getStudent(Integer studentId) {
        logger.debug("Pobieranie studenta o id: {}", studentId);
        return studentRepository.findById(studentId);
    }

    @Override
    public Student setStudent(Student student) {
        if (student.getStudentId() == null) {
            logger.info("Tworzenie nowego studenta: {} {}", student.getImie(), student.getNazwisko());
        } else {
            logger.info("Aktualizacja studenta o id: {}", student.getStudentId());
        }
        return studentRepository.save(student);
    }

    @Override
    public void deleteStudent(Integer studentId) {
        logger.info("Usuwanie studenta o id: {}", studentId);
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student o id " + studentId + " nie istnieje"));
        studentRepository.delete(student);
        logger.info("Usunięto studenta o id: {}", studentId);
    }

    @Override
    public Page<Student> getStudenci(Pageable pageable) {
        logger.debug("Pobieranie studentów, strona: {}, rozmiar: {}", pageable.getPageNumber(), pageable.getPageSize());
        return studentRepository.findAll(pageable);
    }

    @Override
    public Optional<Student> getStudentByNrIndeksu(String nrIndeksu) {
        logger.debug("Wyszukiwanie studenta po nr indeksu: {}", nrIndeksu);
        return studentRepository.findByNrIndeksu(nrIndeksu);
    }

    @Override
    public List<Student> getStudenciByNazwisko(String nazwisko) {
        logger.debug("Wyszukiwanie studentów po nazwisku zaczynającym się od: {}", nazwisko);
        return studentRepository.findByNazwiskoStartsWithIgnoreCase(nazwisko);
    }
}
