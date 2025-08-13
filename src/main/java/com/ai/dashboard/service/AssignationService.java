package com.ai.dashboard.service;

import com.ai.dashboard.dto.UtilisateurTachesDTO;
import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.model.Projet;
import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.AssignationRepository;
import com.ai.dashboard.repository.ProjetRepository;
import com.ai.dashboard.repository.TacheRepository;
import com.ai.dashboard.repository.UtilisateurRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AssignationService {

    private final AssignationRepository assignationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TacheRepository tacheRepository;
    private final ProjetRepository projetRepository;

    public AssignationService(
            AssignationRepository assignationRepository,
            UtilisateurRepository utilisateurRepository,
            TacheRepository tacheRepository,
            ProjetRepository projetRepository) {
        this.assignationRepository = assignationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.tacheRepository = tacheRepository;
        this.projetRepository = projetRepository;
    }

    public List<Assignation> getAll() {
        Utilisateur user = getCurrentUser();

        if (user.getRole() == Utilisateur.Role.ADMIN) {
            return assignationRepository.findAll();
        }

        return assignationRepository.findAll().stream()
                .filter(a -> a.getTache().getProjet().getChefDeProjet().getId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    public Assignation save(Assignation assignation) {
        Utilisateur user = getCurrentUser();

        // 🔧 Création dynamique de tâche si idTache est null
        if (assignation.getTache() != null && assignation.getTache().getIdTache() == null) {
            Tache tache = assignation.getTache();

            // 🔗 Lier au projet
            if (tache.getProjet() == null && assignation.getProjet() != null) {
                Projet projet = projetRepository.findById(assignation.getProjet().getIdProjet())
                        .orElseThrow(() -> new RuntimeException("Projet non trouvé"));
                tache.setProjet(projet);
            }

            // 📌 Valeurs par défaut
            if (tache.getStatut() == null) tache.setStatut(Tache.Statut.A_FAIRE);
            if (tache.getDateDeadline() == null) tache.setDateDeadline(LocalDate.now().plusDays(7));

            // 💾 Sauvegarder la tâche
            tache = tacheRepository.save(tache);
            assignation.setTache(tache);
        }

        // 🔐 Vérification autorisations
        if (user.getRole() == Utilisateur.Role.ADMIN) {
            return assignationRepository.save(assignation);
        }

        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                assignation.getTache().getProjet().getChefDeProjet().getId().equals(user.getId())) {
            return assignationRepository.save(assignation);
        }

        throw new SecurityException("Vous ne pouvez assigner que des tâches de vos projets.");
    }

    public Assignation getById(Long id) {
        Assignation assignation = assignationRepository.findById(id).orElse(null);
        if (assignation == null) return null;

        Utilisateur user = getCurrentUser();

        if (user.getRole() == Utilisateur.Role.ADMIN ||
                assignation.getTache().getProjet().getChefDeProjet().getId().equals(user.getId())) {
            return assignation;
        }

        throw new SecurityException("Accès interdit à cette assignation.");
    }

    public void delete(Long id) {
        Assignation assignation = assignationRepository.findById(id).orElse(null);
        if (assignation == null) return;

        Utilisateur user = getCurrentUser();

        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                assignation.getTache().getProjet().getChefDeProjet().getId().equals(user.getId())) {
            assignationRepository.deleteById(id);
        } else {
            throw new SecurityException("Suppression non autorisée.");
        }
    }

    public List<UtilisateurTachesDTO> getUtilisateursAvecTaches() {
        Utilisateur user = getCurrentUser();
        List<Assignation> all = assignationRepository.findAll();

        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET) {
            all = all.stream()
                    .filter(a -> a.getTache().getProjet().getChefDeProjet().getId().equals(user.getId()))
                    .collect(Collectors.toList());
        }

        Map<Long, List<Assignation>> grouped = all.stream()
                .collect(Collectors.groupingBy(a -> a.getUtilisateur().getId()));

        return grouped.values().stream().map(assignations -> {
            Utilisateur utilisateur = assignations.get(0).getUtilisateur();
            List<Tache> taches = assignations.stream()
                    .map(Assignation::getTache)
                    .collect(Collectors.toList());
            return new UtilisateurTachesDTO(utilisateur, taches);
        }).collect(Collectors.toList());
    }

    private Utilisateur getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email).orElseThrow();
    }
}
