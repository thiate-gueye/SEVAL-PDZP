package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifFormations;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "suivi_formations", schema = "form")
public class SuiviFormations {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    PlanifFormations planning;
    @Transient
    private Long codePlanning;
    private String formateur;
    private String lieu;
    private int membreHommes;
    private int membreFemmes;
    private int membreJeunes;
    @Transient
    private StatutEcarts statut;
    private LocalDate dateFormation;
    private double taux;
    private String commentaire;

    public String formatNumber(int nombre) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(nombre);
    }

    public String getBadge(){
        return switch (this.statut) {
            case A_PREPARER -> "badge badge-passation";
            case CRITIQUE, RETARD -> "badge badge-annule";
            case CONFORME -> "badge badge-acheve";
            case SURVEILLANCE -> "badge badge-provisoire";
        };
    }
}
