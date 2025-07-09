package com.ai.dashboard.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProjet;

    private String titre;
    private String description;
    private LocalDate dateCreation;
    private LocalDate dateDeadline;

    // Le chef de projet
    @ManyToOne
    @JsonIgnore
    private Utilisateur chefDeProjet;

    // Liste des participations (membres affectés)
    @OneToMany(mappedBy = "projet")
    @JsonIgnore
    private List<Participation> participations;

    // Liste des tâches
    @OneToMany(mappedBy = "projet")
    @JsonIgnore
    private List<Tache> taches;
}
