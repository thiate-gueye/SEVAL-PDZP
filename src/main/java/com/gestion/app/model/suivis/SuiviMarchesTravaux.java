package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "suivi_marches_travaux", schema = "mch")
public class SuiviMarchesTravaux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private PlanifMarchesTravaux planning;
    @Transient
    private String codePlanning;
    private double tauxExecution;
    private int annee;
    private String mois;
    private LocalDate dateSuivi;
    private String commentaire;

}
