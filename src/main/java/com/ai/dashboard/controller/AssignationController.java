package com.ai.dashboard.controller;

import com.ai.dashboard.dto.UtilisateurTachesDTO;
import com.ai.dashboard.model.Assignation;
import com.ai.dashboard.service.AssignationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignations")
@CrossOrigin("*")
public class AssignationController {

    private final AssignationService assignationService;

    public AssignationController(AssignationService assignationService) {
        this.assignationService = assignationService;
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
}
