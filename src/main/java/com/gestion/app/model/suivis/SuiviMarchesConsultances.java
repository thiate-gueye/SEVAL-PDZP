package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "suivi_marches_consultances", schema = "mch")
public class SuiviMarchesConsultances {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private PlanifMarchesConsultances planning;
    @Transient
    private String codePlanning;
    @Column(name = "dr_demarrage")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dd;
    @Column(name = "dr_rom")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dnm;
    @Column(name = "dr_provisoire")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate drp;
    @Column(name = "dr_definitive")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate drd;
    private double tauxExecution;
    private int annee;
    private String mois;
    private LocalDate dateSuivi;
    private String commentaire;
}
