package com.gestion.app.model.activites;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.gestion.app.model.suivis.StatutEcarts;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Data
@Entity
@Table(name = "suivi_ptba", schema = "act")
@AllArgsConstructor
@NoArgsConstructor
public class SuiviPTBA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(name = "tache_id")
    @JsonBackReference
    private Taches tache;
    private StatutPTBA statut = StatutPTBA.NON_DU;
    @Transient
    private StatutEcarts statutAlert;
    private LocalDate dateRealise;
    private String commentaire;
    private int annee;

    public SuiviPTBA(Taches th, int annee) {
        this.tache = th;
        this.annee = annee;
    }

    public String getEcart(LocalDate prevue){
        long ecart = ChronoUnit.DAYS.between(Objects.requireNonNullElseGet(this.dateRealise, LocalDate::now), prevue);
        if(ecart > 0)
            return "+" +ecart+" jour(s)";
        return ecart+" jour(s)";
    }
    public String getBadge() {
        return switch (this.statut) {
            case EN_COURS -> "badge badge-passation";
            case REALISEE -> "badge badge-acheve";
            case NON_DU -> "badge badge-non-du";
        };
    }

    public String getBadgeAlert(){
        return switch (this.statutAlert) {
            case A_PREPARER -> "badge badge-passation";
            case CRITIQUE, RETARD -> "badge badge-annule";
            case CONFORME -> "badge badge-acheve";
            case SURVEILLANCE -> "badge badge-provisoire";
        };
    }
}
