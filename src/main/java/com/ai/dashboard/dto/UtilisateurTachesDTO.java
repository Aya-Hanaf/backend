package com.ai.dashboard.dto;

import com.ai.dashboard.model.Tache;
import com.ai.dashboard.model.Utilisateur;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UtilisateurTachesDTO {
    private Utilisateur utilisateur;
    private List<Tache> taches;
}
