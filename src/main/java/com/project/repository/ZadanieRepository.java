package com.project.repository;

import com.project.model.Zadanie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ZadanieRepository extends JpaRepository<Zadanie, Integer> {

    Page<Zadanie> findByProjekt_ProjektId(Integer projektId, Pageable pageable);
}
