package com.ai.dashboard.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateAffectation;

    @ManyToOne
    private Utilisateur utilisateur;

    @ManyToOne
    private Projet projet;
}
