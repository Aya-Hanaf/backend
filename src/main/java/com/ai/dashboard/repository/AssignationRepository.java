package com.ai.dashboard.repository;

import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignationRepository extends JpaRepository<Assignation, Long> {
    List<Assignation> findByTache_IdTache(Long idTache);
    List<Assignation> findByUtilisateurId(Long utilisateurId);

    // pour récupérer les assignations d’un utilisateur
    List<Assignation> findByUtilisateur(Utilisateur utilisateur);
}
