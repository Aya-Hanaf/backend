package com.ai.dashboard.service;

import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.repository.TacheRepository;
import com.ai.dashboard.repository.UtilisateurRepository;
import com.ai.dashboard.repository.AssignationRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TacheService {

    private final TacheRepository tacheRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AssignationRepository assignationRepository;

    public TacheService(
            TacheRepository tacheRepository,
            UtilisateurRepository utilisateurRepository,
            AssignationRepository assignationRepository
    ) {
        this.tacheRepository = tacheRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.assignationRepository = assignationRepository;
    }

    public List<Tache> getAll() {
        Utilisateur user = getCurrentUser();
        if (user.getRole() == Utilisateur.Role.ADMIN) {
            return tacheRepository.findAll();
        }
        return tacheRepository.findByProjet_ChefDeProjet_Id(user.getId());
    }

    public Tache getById(Long id) {
        Tache tache = tacheRepository.findById(id).orElse(null);
        Utilisateur user = getCurrentUser();

        if (tache == null) return null;

        if (
                user.getRole() == Utilisateur.Role.ADMIN ||
                        tache.getProjet().getChefDeProjet().getId().equals(user.getId())
        ) {
            return tache;
        }

        throw new SecurityException("Accès interdit à cette tâche.");
    }

    public Tache save(Tache tache) {
        Utilisateur user = getCurrentUser();

        // Si l'utilisateur est un ADMIN, il peut modifier ou créer n'importe quelle tâche
        if (user.getRole() == Utilisateur.Role.ADMIN) {
            return tacheRepository.save(tache);
        }

        // Si l'utilisateur est un CHEF_DE_PROJET, il peut modifier les tâches de son propre projet
        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                tache.getProjet().getChefDeProjet().getId().equals(user.getId())) {
            return tacheRepository.save(tache);
        }

        // Si aucune condition n'est remplie, l'utilisateur n'a pas les droits nécessaires
        throw new SecurityException("Vous ne pouvez créer ou modifier une tâche que dans vos propres projets.");
    }


    public void delete(Long id) {
        Tache tache = tacheRepository.findById(id).orElse(null);
        Utilisateur user = getCurrentUser();

        if (tache == null) return;

        if (
                user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                        tache.getProjet().getChefDeProjet().getId().equals(user.getId())
        ) {
            tacheRepository.deleteById(id);
        } else {
            throw new SecurityException("Suppression interdite pour cette tâche.");
        }
    }

    /**
     *  méthode : Retourne les tâches assignées à l’utilisateur connecté
     */
    public List<Tache> getTachesByUtilisateurEmail(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Assignation> assignations = assignationRepository.findByUtilisateur(utilisateur);

        return assignations.stream()
                .map(Assignation::getTache)
                .distinct()
                .collect(Collectors.toList());
    }

    private Utilisateur getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email).orElseThrow();
    }
}
