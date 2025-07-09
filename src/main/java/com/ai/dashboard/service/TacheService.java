package com.ai.dashboard.service;

import com.ai.dashboard.model.Tache;
import com.ai.dashboard.repository.TacheRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TacheService {

    private final TacheRepository tacheRepository;

    public TacheService(TacheRepository tacheRepository) {
        this.tacheRepository = tacheRepository;
    }

    public List<Tache> getAll() {
        return tacheRepository.findAll();
    }

    public Tache save(Tache tache) {
        return tacheRepository.save(tache);
    }

    public Tache getById(Long id) {
        return tacheRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        tacheRepository.deleteById(id);
    }
}
