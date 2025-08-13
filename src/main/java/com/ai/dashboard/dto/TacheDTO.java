package com.ai.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TacheDTO {
    private Long idTache;
    private String titre;
    private String description;
    private String statut;
    private String priorite;
    private LocalDate dateDeadline;
    private Long idProjet;
}
