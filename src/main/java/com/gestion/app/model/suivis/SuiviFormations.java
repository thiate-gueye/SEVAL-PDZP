package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifFormations;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;

@Data
@Entity
@Table(name = "suivi_formations", schema = "form")
public class SuiviFormations {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(cascade = CascadeType.ALL)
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
        if(this.statut != null){
            return switch (this.statut) {
                case A_PREPARER -> "badge badge-passation";
                case CRITIQUE, RETARD -> "badge badge-annule";
                case CONFORME -> "badge badge-acheve";
                case SURVEILLANCE -> "badge badge-provisoire";
            };
        }
        return "";
    }

    public String getEcart(LocalDate prevue){
        if(prevue != null) {
            long ecart = ChronoUnit.DAYS.between(Objects.requireNonNullElseGet(this.dateFormation, LocalDate::now), prevue);
            if(ecart > 0)
                return "+" +ecart+" jour(s)";
            return ecart+" jour(s)";
        }
        return "NA";
    }
}
