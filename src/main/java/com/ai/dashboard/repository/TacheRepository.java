package com.ai.dashboard.repository;

import com.ai.dashboard.model.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByProjet_ChefDeProjet_Id(Long id);
}
