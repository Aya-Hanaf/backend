package com.ai.dashboard.controller;

import com.ai.dashboard.model.Tache;
import com.ai.dashboard.service.TacheService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taches")
@CrossOrigin("*")
public class TacheController {

    private final TacheService tacheService;

    public TacheController(TacheService tacheService) {
        this.tacheService = tacheService;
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
        return tacheService.save(tache);
    }

    @PutMapping("/{id}")
    public Tache update(@PathVariable Long id, @RequestBody Tache updated) {
        Tache existing = tacheService.getById(id);
        if (existing != null) {
            existing.setTitre(updated.getTitre());
            existing.setDescription(updated.getDescription());
            existing.setStatut(updated.getStatut());
            existing.setPriorite(updated.getPriorite());
            existing.setDateDeadline(updated.getDateDeadline());
            existing.setProjet(updated.getProjet());
            return tacheService.save(existing);
        } else {
            return null;
        }
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tacheService.delete(id);
    }
}
