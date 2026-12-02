package com.gestion.app.model.projet;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
    @ManyToOne
    @JsonBackReference
    private Indicateurs indicateur;
    private int annee;
    private int mois;
    private int valeur;
    private int taux;
    @Enumerated(EnumType.STRING)
    private SourceSuiviIndicateur source = SourceSuiviIndicateur.MANUEL;
}
