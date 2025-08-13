package com.ai.dashboard.repository;

import com.ai.dashboard.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjetRepository extends JpaRepository<Projet, Long> {
    List<Projet> findByChefDeProjet_Id(Long id);
}
