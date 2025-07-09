package com.ai.dashboard.service;

import com.ai.dashboard.model.Participation;
import com.ai.dashboard.repository.ParticipationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParticipationService {

    private final ParticipationRepository participationRepository;

    public ParticipationService(ParticipationRepository participationRepository) {
        this.participationRepository = participationRepository;
    }

    public List<Participation> getAll() {
        return participationRepository.findAll();
    }

    public Participation save(Participation participation) {
        return participationRepository.save(participation);
    }

    public Participation getById(Long id) {
        return participationRepository.findById(id).orElse(null);
    }
}
