package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "suivis_indicateurs", schema = "prj")
public class SuivisIndicateurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String code;
    @ManyToOne
    private Indicateurs indicateur;
    @Transient
    private String codeInd;
    private double valeur;
    private double taux;
    private int annee;
    private String mois;
    private LocalDate dateSuivi;
    private String commentaire;
}
