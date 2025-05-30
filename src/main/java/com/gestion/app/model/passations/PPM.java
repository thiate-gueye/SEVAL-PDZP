package com.gestion.app.model.passations;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "plan_passation", schema = "ppm")
public class PPM {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "reference", nullable = false, unique = true)
    private String reference;
    @Column(name = "designation", nullable = false)
    private String designation;
    @Column(name = "type", nullable = false)
    private TypesMarche typeMarche;
    @Column(name = "mode", nullable = false)
    private ModesPassation modePassation;
    @Column(name = "montant_estime", nullable = false)
    private Double montantEstime;
    @Column(name = "trimestre_prevu", nullable = false)
    private String trimestrePrevu;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(name = "lancement_prevu", nullable = false)
    private LocalDate lancementPrevu;

    @Column(name = "montant_reel")
    private Double montantReel;

    @ManyToOne
    private Fournisseurs fournisseurs;

    private StatutsPassation statut = StatutsPassation.PLANIFIE;

    public String getBadgeClass() {
        return switch (this.statut) {
            case PLANIFIE -> "badge-planifie";
            case EN_PREPARATION -> "badge-preparation";
            case LANCE -> "badge-lance";
            case PLIS_OUVERTS -> "badge-plis";
            case EN_EVALUATION -> "badge-evaluation";
            case ATTRIBUTION_PROVISOIRE -> "badge-provisoire";
            case ATTRIBUTION_DEFINITIVE -> "badge-definitive";
            case ORDRE_DE_SERVICE_DONNE -> "badge-os";
            case EN_EXECUTION -> "badge-execution";
            case ACHEVE -> "badge-acheve";
            case RESILIE_ANNULE, REJETE_SANS_SUITE -> "badge-annule";
        };
    }

    public String getBadgeClassType() {
        return switch (this.typeMarche) {
            case TRAVAUX -> "badge-travaux";
            case FOURNITURES -> "badge-fournitures";
            case CONSULTANCES -> "badge-consultance";
        };
    }
}
