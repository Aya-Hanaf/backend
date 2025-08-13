package com.ai.dashboard.controller;

import com.ai.dashboard.dto.UtilisateurTachesDTO;
import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.AssignationRepository;
import com.ai.dashboard.repository.UtilisateurRepository;
import com.ai.dashboard.service.AssignationService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignations")
@CrossOrigin("*")
public class AssignationController {

    private final AssignationService assignationService;
    private final AssignationRepository assignationRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AssignationController(
            AssignationService assignationService,
            AssignationRepository assignationRepository,
            UtilisateurRepository utilisateurRepository
    ) {
        this.assignationService = assignationService;
        this.assignationRepository = assignationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    public List<Assignation> getAll() {
        return assignationService.getAll();
    }

    @GetMapping("/{id}")
    public Assignation getById(@PathVariable Long id) {
        return assignationService.getById(id);
    }

    @PostMapping
    public Assignation create(@RequestBody Assignation assignation) {
        return assignationService.save(assignation);
    }

    @PutMapping("/{id}")
    public Assignation update(@PathVariable Long id, @RequestBody Assignation updated) {
        Assignation existing = assignationService.getById(id);
        if (existing != null) {
            existing.setDateAssignation(updated.getDateAssignation());
            existing.setUtilisateur(updated.getUtilisateur());
            existing.setTache(updated.getTache());
            return assignationService.save(existing);
        } else {
            return null;
        }
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        assignationService.delete(id);
    }

    @GetMapping("/utilisateurs-taches")
    public List<UtilisateurTachesDTO> getUtilisateursAvecTaches() {
        return assignationService.getUtilisateursAvecTaches();
    }

    @GetMapping("/tache/{idTache}")
    public List<Utilisateur> getUtilisateursParTache(@PathVariable Long idTache) {
        return assignationRepository.findByTache_IdTache(idTache).stream()
                .map(Assignation::getUtilisateur)
                .distinct()
                .toList();
    }

    @GetMapping("/mes-assignations")
    public List<Tache> getMesTachesAssignees() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Assignation> assignations = assignationRepository.findByUtilisateurId(user.getId());

        return assignations.stream()
                .map(Assignation::getTache)
                .toList();
    }
}
