package com.ai.dashboard.controller;

import com.ai.dashboard.dto.ProjetParticipantsDTO;
import com.ai.dashboard.model.Projet;
import com.ai.dashboard.service.ProjetService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@CrossOrigin("*")
public class ProjetController {

    private final ProjetService projetService;

    public ProjetController(ProjetService projetService) {
        this.projetService = projetService;
    }

    @GetMapping
    public List<Projet> getAll() {
        return projetService.getAll();
    }

    @GetMapping("/{id}")
    public Projet getById(@PathVariable Long id) {
        return projetService.getById(id);
    }

    @PostMapping
    public Projet create(@RequestBody Projet projet) {
        return projetService.save(projet);
    }

    @PutMapping("/{id}")
    public Projet update(@PathVariable Long id, @RequestBody Projet updatedProjet) {
        Projet existing = projetService.getById(id);
        if (existing != null) {
            existing.setTitre(updatedProjet.getTitre());
            existing.setDescription(updatedProjet.getDescription());
            existing.setDateCreation(updatedProjet.getDateCreation());
            existing.setDateDeadline(updatedProjet.getDateDeadline());
            existing.setChefDeProjet(updatedProjet.getChefDeProjet());
            return projetService.save(existing);
        } else {
            return null;
        }
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        projetService.delete(id);
    }

    @GetMapping("/{id}/participants")
    public ProjetParticipantsDTO getParticipants(@PathVariable Long id) {
        return projetService.getParticipantsForProjet(id);
    }
}
