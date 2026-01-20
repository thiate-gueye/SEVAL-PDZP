package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "suivi_marches_fournitures", schema = "mch")
public class SuiviMarchesFournitures {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private PlanifMarchesFournitures planning;
    @Transient
    private String codePlanning;
    private LocalDate dateReception;
    private String lieuReception;
    @Transient
    private StatutEcarts statut;
    private double tauxExecution;
    private String commentaire;

    public String getBadge(){
        return switch (this.statut) {
            case A_PREPARER -> "badge badge-passation";
            case CRITIQUE, RETARD -> "badge badge-annule";
            case CONFORME -> "badge badge-acheve";
            case SURVEILLANCE -> "badge badge-provisoire";
        };
    }
}
