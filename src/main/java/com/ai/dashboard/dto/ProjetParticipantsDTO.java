package com.ai.dashboard.dto;

import com.ai.dashboard.model.Utilisateur;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ProjetParticipantsDTO {
    private Long projetId;
    private String projetTitre;
    private List<Utilisateur> participants;
}
