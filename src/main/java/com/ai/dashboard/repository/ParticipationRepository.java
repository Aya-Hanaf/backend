package com.ai.dashboard.repository;

import com.ai.dashboard.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    // Rechercher par l'id du projet
    List<Participation> findByProjet_IdProjet(Long projetId);
}
