package com.ai.dashboard.service;

import com.ai.dashboard.dto.UtilisateurTachesDTO;
import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.AssignationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AssignationService {

    private final AssignationRepository assignationRepository;

    public AssignationService(AssignationRepository assignationRepository) {
        this.assignationRepository = assignationRepository;
    }

    public List<Assignation> getAll() {
        return assignationRepository.findAll();
    }

    public Assignation save(Assignation assignation) {
        return assignationRepository.save(assignation);
    }

    public Assignation getById(Long id) {
        return assignationRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        assignationRepository.deleteById(id);
    }

    // méthode pour lister les utilisateurs et leurs tâches
    public List<UtilisateurTachesDTO> getUtilisateursAvecTaches() {
        List<Assignation> all = assignationRepository.findAll();

        // Grouper par utilisateur
        Map<Long, List<Assignation>> grouped = all.stream()
                .collect(Collectors.groupingBy(a -> a.getUtilisateur().getIdUtilisateur()));

        // Transformer en liste de DTOs
        return grouped.values().stream().map(assignations -> {
            Utilisateur utilisateur = assignations.get(0).getUtilisateur();
            List<Tache> taches = assignations.stream()
                    .map(Assignation::getTache)
                    .collect(Collectors.toList());
            return new UtilisateurTachesDTO(utilisateur, taches);
        }).collect(Collectors.toList());
    }
}
