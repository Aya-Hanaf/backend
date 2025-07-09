package com.ai.dashboard.service;

import com.ai.dashboard.model.Projet;
import com.ai.dashboard.repository.ProjetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjetService {

    private final ProjetRepository projetRepository;

    public ProjetService(ProjetRepository projetRepository) {
        this.projetRepository = projetRepository;
    }

    public List<Projet> getAll() {
        return projetRepository.findAll();
    }

    public Projet save(Projet projet) {
        return projetRepository.save(projet);
    }

    public Projet getById(Long id) {
        return projetRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        projetRepository.deleteById(id);
    }

}
