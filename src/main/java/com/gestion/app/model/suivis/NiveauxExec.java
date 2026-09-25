package com.gestion.app.model.suivis;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "niveaux_execution", schema = "mch")
public class NiveauxExec {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int annee= LocalDate.now().getYear();
    private int mois = LocalDate.now().getMonthValue();
    private double taux = 0.0;
    @ManyToOne(cascade = CascadeType.ALL)
    private SuiviMarchesTravaux suivi;
}
