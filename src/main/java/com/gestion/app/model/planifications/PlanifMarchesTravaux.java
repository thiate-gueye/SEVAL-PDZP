package com.gestion.app.model.planifications;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.projet.Indicateurs;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.util.Locale;

@Data
@Entity
@Table(name = "planning_marches_travaux", schema = "mch")
public class PlanifMarchesTravaux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private Marches marche;
    @Transient
    private String codeMarche;
    @ManyToOne
    private Indicateurs indicateur;
    @Transient
    private Long idInd;
    private String village;
    private String nature;
    private double quantite;
    private StatutPlanning statut = StatutPlanning.PLANIFIE;
    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "association_id", foreignKey = @ForeignKey(name = "fk_planif_association"))
    private Associations association;


    public String formatNumber() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.quantite);
    }
    public String getBadge() {
        return switch (this.statut) {
            case NON_DU -> "badge badge-non-du";
            case PLANIFIE -> "badge badge-planifie";
            case EN_EXECUTION -> "badge badge-execution";
            case ACHEVEE -> "badge badge-acheve";
        };
    }
}
