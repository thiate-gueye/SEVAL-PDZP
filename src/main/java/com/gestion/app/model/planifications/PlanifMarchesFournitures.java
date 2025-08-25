package com.gestion.app.model.planifications;

import com.gestion.app.model.activites.Marches;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "planning_marches_fournitures", schema = "mch")
public class PlanifMarchesFournitures {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private Marches marche;
    @Transient
    private String codeMarche;
    private String lieuLivraison;
    private LocalDate dateLivraison;
    private String nature;
    private double quantite;
    private StatutPlanning statut = StatutPlanning.PLANIFIE;

    public String formatNumber() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.quantite);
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
