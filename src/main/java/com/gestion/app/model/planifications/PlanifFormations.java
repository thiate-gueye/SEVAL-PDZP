package com.gestion.app.model.planifications;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.projet.ZonesInterventions;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "planning_formations", schema = "form")
public class PlanifFormations {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private Activites activite;
    @Transient
    private String codeActivite;
    private String thematique;
    @ManyToOne
    private ZonesInterventions zone;
    @Transient
    private String codeZone;
    private int participants;
    private double budget;
    private String sourceFinancement;
    private int nbreJour;
    private LocalDate dateFormation;
    private StatutPlanning statut = StatutPlanning.PLANIFIE;

    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }

    public String getBadge() {
        return switch (this.statut) {
            case PLANIFIE -> "badge badge-planifie";
            case EN_EXECUTION -> "badge badge-execution";
            case ACHEVEE -> "badge badge-acheve";
            case ANNULEE -> "badge badge-annule";
        };
    }
}
