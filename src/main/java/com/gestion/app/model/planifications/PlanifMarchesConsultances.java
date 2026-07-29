package com.gestion.app.model.planifications;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.projet.Indicateurs;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "planning_marches_consultances", schema = "mch")
public class PlanifMarchesConsultances {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    @Column(name = "dp_demarrage")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dpd;
    @Column(name = "dp_rom")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dnm;
    @Column(name = "dp_provisoire")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate drp;
    @Column(name = "dp_definitive")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate drd;
    private StatutPlanning statut = StatutPlanning.PLANIFIE;
    @ManyToOne
    private Marches marche;
    @Transient
    private String codeMarche;
    @ManyToOne
    private Indicateurs indicateur;
    @Transient
    private Long idInd;

    public String getBadge() {
        return switch (this.statut) {
            case NON_DU -> "badge badge-non-du";
            case PLANIFIE -> "badge badge-planifie";
            case EN_EXECUTION -> "badge badge-execution";
            case ACHEVEE -> "badge badge-acheve";
        };
    }

}