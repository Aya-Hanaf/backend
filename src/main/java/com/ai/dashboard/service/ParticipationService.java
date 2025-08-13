package com.ai.dashboard.service;

import com.ai.dashboard.model.Participation;
import com.ai.dashboard.model.Projet;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.ParticipationRepository;
import com.ai.dashboard.repository.ProjetRepository;
import com.ai.dashboard.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.stream.Collectors;


import java.util.List;

@Service
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProjetRepository projetRepository;

    public ParticipationService(
            ParticipationRepository participationRepository,
            UtilisateurRepository utilisateurRepository,
            ProjetRepository projetRepository) {
        this.participationRepository = participationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.projetRepository = projetRepository;
    }

    public List<Participation> getAll() {
        return participationRepository.findAll();
    }

    public Participation save(Participation participation) {
        Long userId = participation.getUtilisateur().getId();
        Long projetId = participation.getProjet().getIdProjet();

        Utilisateur utilisateur = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec id : " + userId));
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new IllegalArgumentException("Projet non trouvé avec id : " + projetId));

        participation.setUtilisateur(utilisateur);
        participation.setProjet(projet);

        return participationRepository.save(participation);
    }

    public Participation getById(Long id) {
        return participationRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        participationRepository.deleteById(id);
    }

    public List<Utilisateur> getAvailableMembersForProject(Long projectId) {
        List<Utilisateur> allMembers = utilisateurRepository.findByRole(Utilisateur.Role.MEMBRE);
        List<Participation> participations = participationRepository.findByProjet_IdProjet(projectId);

        Set<Long> assignedMemberIds = participations.stream()
                .map(participation -> participation.getUtilisateur().getId())
                .collect(Collectors.toSet());

        // Filtrer les membres pour exclure ceux déjà assignés au projet
        return allMembers.stream()
                .filter(member -> !assignedMemberIds.contains(member.getId()))
                .collect(Collectors.toList());
    }
}
