package com.project.repository;

import com.project.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    Optional<Student> findByNrIndeksu(String nrIndeksu);

    Optional<Student> findByNrIndeksuStartsWith(String nrIndeksu);

    java.util.List<Student> findByNazwiskoStartsWithIgnoreCase(String nazwisko);
}
