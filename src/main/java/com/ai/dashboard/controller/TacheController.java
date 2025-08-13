package com.ai.dashboard.controller;

import com.ai.dashboard.dto.TacheDTO;
import com.ai.dashboard.model.Projet;
import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.ProjetRepository;
import com.ai.dashboard.service.TacheService;
import com.ai.dashboard.service.UtilisateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taches")
@CrossOrigin("*")
public class TacheController {

    private final TacheService tacheService;
    private final ProjetRepository projetRepository;
    private final UtilisateurService utilisateurService;

    public TacheController(TacheService tacheService,
                           ProjetRepository projetRepository,
                           UtilisateurService utilisateurService) {
        this.tacheService = tacheService;
        this.projetRepository = projetRepository;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public List<Tache> getAll() {
        return tacheService.getAll();
    }

    @GetMapping("/{id}")
    public Tache getById(@PathVariable Long id) {
        return tacheService.getById(id);
    }

    @PostMapping
    public Tache create(@RequestBody Tache tache) {
        if (tache.getProjet() != null && tache.getProjet().getIdProjet() != null) {
            Projet projet = projetRepository.findById(tache.getProjet().getIdProjet())
                    .orElseThrow(() -> new IllegalArgumentException("Projet introuvable"));
            tache.setProjet(projet);
        }
        return tacheService.save(tache);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TacheDTO> update(@PathVariable Long id,
                                           @RequestBody Tache updated,
                                           Authentication authentication) {
        Tache existing = tacheService.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        Utilisateur user = utilisateurService.findByEmail(authentication.getName());

        // ADMIN → tout modifier
        if (user.getRole() == Utilisateur.Role.ADMIN) {
            Tache saved = applyAndSave(existing, updated);
            return ResponseEntity.ok(mapToDto(saved));
        }

        // CHEF_DE_PROJET → uniquement ses projets
        if (user.getRole() == Utilisateur.Role.CHEF_DE_PROJET &&
                existing.getProjet() != null &&
                existing.getProjet().getChefDeProjet() != null &&
                existing.getProjet().getChefDeProjet().getId().equals(user.getId())) {

            Tache saved = applyAndSave(existing, updated);
            return ResponseEntity.ok(mapToDto(saved));
        }

        // Sinon → 403 Forbidden
        return ResponseEntity.status(403).build();
    }

    private Tache applyAndSave(Tache existing, Tache updated) {
        existing.setTitre(updated.getTitre());
        existing.setDescription(updated.getDescription());
        existing.setStatut(updated.getStatut());
        existing.setPriorite(updated.getPriorite());
        existing.setDateDeadline(updated.getDateDeadline());

        if (updated.getProjet() != null && updated.getProjet().getIdProjet() != null) {
            Projet projet = projetRepository.findById(updated.getProjet().getIdProjet())
                    .orElseThrow(() -> new IllegalArgumentException("Projet introuvable"));
            existing.setProjet(projet);
        } else {
            existing.setProjet(null);
        }

        return tacheService.save(existing);
    }

    private TacheDTO mapToDto(Tache t) {
        return new TacheDTO(
                t.getIdTache(),
                t.getTitre(),
                t.getDescription(),
                t.getStatut() != null ? t.getStatut().name() : null,
                t.getPriorite(),
                t.getDateDeadline(),
                t.getProjet() != null ? t.getProjet().getIdProjet() : null
        );
    }


    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tacheService.delete(id);
    }

    @GetMapping("/light")
    public List<TacheDTO> getAllLight() {
        return tacheService.getAll().stream()
                .map(t -> new TacheDTO(
                        t.getIdTache(),
                        t.getTitre(),
                        t.getDescription(),
                        t.getStatut() != null ? t.getStatut().name() : null,
                        t.getPriorite(),
                        t.getDateDeadline(),
                        t.getProjet() != null ? t.getProjet().getIdProjet() : null
                ))
                .toList();
    }

    @GetMapping("/mes-taches")
    public ResponseEntity<List<TacheDTO>> getMesTaches(Authentication authentication) {
        String email = authentication.getName();
        List<Tache> taches = tacheService.getTachesByUtilisateurEmail(email);

        if (taches == null) taches = List.of();

        List<TacheDTO> dtos = taches.stream().map(t -> new TacheDTO(
                t.getIdTache(),
                t.getTitre(),
                t.getDescription(),
                t.getStatut() != null ? t.getStatut().name() : null,
                t.getPriorite(),
                t.getDateDeadline(),
                t.getProjet() != null ? t.getProjet().getIdProjet() : null
        )).toList();

        return ResponseEntity.ok(dtos);
    }
}
