package com.ai.dashboard.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateAssignation;

    @ManyToOne
    private Utilisateur utilisateur;

    @ManyToOne
    private Tache tache;

    @ManyToOne
    private Projet projet;
}
