package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Data
@Entity
@Table(name = "suivi_marches_consultances", schema = "mch")
public class SuiviMarchesConsultances {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    @ManyToOne(cascade = CascadeType.ALL)
    private PlanifMarchesConsultances planning;
    @Transient
    private String codePlanning;
    private String etape;
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dateReelle;
    @Transient
    private StatutEcarts statut;
    private String commentaire;

    public String getEcart(LocalDate prevue){
        long ecart = ChronoUnit.DAYS.between(Objects.requireNonNullElseGet(this.dateReelle, LocalDate::now), prevue);
        if(ecart > 0)
            return "+" +ecart+" jour(s)";
        return ecart+" jour(s)";
    }

    public LocalDate getDatePrevue(String etape){
        if(etape.equals("Démarrage"))
            return this.getPlanning().getDpd();
        if(etape.equals("Note méthodologique"))
            return this.getPlanning().getDnm();
        if(etape.equals("Rapport provisoire"))
            return this.getPlanning().getDrp();
        if(etape.equals("Rapport définitif"))
            return this.getPlanning().getDrd();
        return null;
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
        return "badge";
    }
}
