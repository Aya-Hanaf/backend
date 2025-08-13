package com.ai.dashboard.controller;

import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.service.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin("*")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // GET all users
    @GetMapping
    public List<Utilisateur> getAll() {
        return utilisateurService.getAll();
    }

    // GET user by ID
    @GetMapping("/{id}")
    public Utilisateur getById(@PathVariable Long id) {
        return utilisateurService.getById(id);
    }

    // CREATE user
    @PostMapping
    public Utilisateur create(@RequestBody Utilisateur utilisateur) {
        return utilisateurService.save(utilisateur);
    }

    // UPDATE user
    @PutMapping("/{id}")
    public Utilisateur update(@PathVariable Long id, @RequestBody Utilisateur updatedUser) {
        Utilisateur existing = utilisateurService.getById(id);
        if (existing != null) {
            existing.setNom(updatedUser.getNom());
            existing.setPrenom(updatedUser.getPrenom());
            existing.setEmail(updatedUser.getEmail());
            if (updatedUser.getMotDePasse() != null && !updatedUser.getMotDePasse().isEmpty()) {
                existing.setMotDePasse(updatedUser.getMotDePasse());
            }
            existing.setRole(updatedUser.getRole());
            return utilisateurService.save(existing);
        } else {
            return null;
        }
    }

    // DELETE user
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        utilisateurService.delete(id);
    }

    //  Récupérer l'utilisateur actuellement connecté
    @GetMapping("/me")
    public Utilisateur getCurrentUser(Authentication authentication) {
        return utilisateurService.getByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    @GetMapping("/membres")
    public List<Utilisateur> getMembres() {
        return utilisateurService.getMembres();
    }
}
