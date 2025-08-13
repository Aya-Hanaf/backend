package com.ai.dashboard.controller;

import com.ai.dashboard.model.Participation;
import com.ai.dashboard.service.ParticipationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/participations")
@CrossOrigin("*")
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @GetMapping
    public List<Participation> getAll() {
        return participationService.getAll();
    }

    @PostMapping
    public Participation create(@RequestBody Participation participation) {
        return participationService.save(participation);
    }

    @GetMapping("/{id}")
    public Participation getById(@PathVariable Long id) {
        return participationService.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        participationService.delete(id);
    }
}
