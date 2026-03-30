package com.gestion.app.model.planifications;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.Taches;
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
    private Taches tache;
    @Transient
    private Long codeTache;
    private String thematique;
    private int budget;
    @ManyToOne
    private ZonesInterventions zone;
    private String lieu;
    @Transient
    private String codeZone;
    private int participants;
    private int nbreJour;
    private LocalDate datePlanning;
    private StatutPlanning statut = StatutPlanning.PLANIFIE;

    public String getBadge() {
        return switch (this.statut) {
            case NON_DU -> "badge badge-non-du";
            case PLANIFIE -> "badge badge-planifie";
            case EN_EXECUTION -> "badge badge-execution";
            case ACHEVEE -> "badge badge-acheve";
        };
    }

    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }
}
