package com.ai.dashboard.service;

import com.ai.dashboard.dto.ProjetParticipantsDTO;
import com.ai.dashboard.model.Projet;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.ProjetRepository;
import com.ai.dashboard.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Service
public class ProjetService {

    private final ProjetRepository projetRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ProjetService(ProjetRepository projetRepository, UtilisateurRepository utilisateurRepository) {
        this.projetRepository = projetRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<Projet> getAll() {
        Utilisateur user = getCurrentUser();
        if (user.getRole() == Utilisateur.Role.ADMIN) {
            return projetRepository.findAll();
        }
        return projetRepository.findByChefDeProjet_Id(user.getId());
    }

    public Projet save(Projet projet) {
        Utilisateur user = getCurrentUser();
        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET) {
            projet.setChefDeProjet(user); // Forcer l’attribution au chef connecté
            return projetRepository.save(projet);
        }
        throw new SecurityException("Vous n'avez pas le droit de créer un projet.");
    }

    public Projet getById(Long id) {
        Projet projet = projetRepository.findById(id).orElse(null);
        Utilisateur user = getCurrentUser();
        if (projet == null) return null;

        if (user.getRole() == Utilisateur.Role.ADMIN ||
                (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                        projet.getChefDeProjet().getId().equals(user.getId()))) {
            return projet;
        }
        throw new SecurityException("Accès interdit à ce projet.");
    }

    public void delete(Long id) {
        Projet projet = projetRepository.findById(id).orElse(null);
        Utilisateur user = getCurrentUser();
        if (projet == null) return;

        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                projet.getChefDeProjet().getId().equals(user.getId())) {
            projetRepository.deleteById(id);
        } else {
            throw new SecurityException("Vous ne pouvez supprimer que vos propres projets.");
        }
    }

    private Utilisateur getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email).orElseThrow();
    }

    public ProjetParticipantsDTO getParticipantsForProjet(Long projetId) {
        Projet projet = projetRepository.findById(projetId).orElseThrow();
        Utilisateur user = getCurrentUser();

        if (user.getRole() == Utilisateur.Role.ADMIN ||
                (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET && projet.getChefDeProjet().getId().equals(user.getId()))) {

            List<Utilisateur> participants = projet.getParticipations().stream()
                    .map(p -> p.getUtilisateur())
                    .toList();

            return new ProjetParticipantsDTO(projet.getIdProjet(), projet.getTitre(), participants);
        }

        throw new SecurityException("Accès interdit.");
    }
}
