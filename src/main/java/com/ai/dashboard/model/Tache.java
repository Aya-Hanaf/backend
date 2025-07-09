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
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTache;

    private String titre;
    private String description;

    @Enumerated(EnumType.STRING)
    private Statut statut;

    private String priorite;
    private LocalDate dateDeadline;

    public enum Statut {
        A_FAIRE,
        EN_COURS,
        TERMINE
    }

    @ManyToOne
    @JsonIgnore
    private Projet projet;

    @OneToMany(mappedBy = "tache")
    @JsonIgnore
    private List<Assignation> assignations;
}
