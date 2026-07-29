package com.gestion.app.model.activites;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.ZonesInterventions;
import jakarta.persistence.*;
import lombok.Data;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "marches", schema = "act")
public class Marches {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code")
    private String code;
    @Column(unique = true)
    private Long codeBAD;
    @OneToOne
    @JoinColumn(name = "tache_id")
    @JsonBackReference
    private Taches tache;
    @Transient
    private Long codeTache;
    private int delaisExecution;
    private TypeMarches typeMarche;
    private double montant;
    @ManyToOne
    private Prestataires prestataire;
    @Transient
    private String codePresta;
    @ManyToOne
    private ZonesInterventions zone;
    @Transient
    private String codeZone;
    private LocalDate ordreService;
    private LocalDate clocture;
    private String commentaire;
    private StatutMarches statut = StatutMarches.NON_DU;

    public String formatNumber(double valeur) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(valeur);
    }

    public String getBadgeType(){
        if(this.typeMarche.equals(TypeMarches.TRAVAUX))
            return "badge badge-travaux";
        else if (this.typeMarche.equals(TypeMarches.FOURNITURES))
            return "badge badge-fournitures";
        else if (this.typeMarche.equals(TypeMarches.CONSULTANCES))
            return "badge badge-consultances";
        else
            return "badge";
    }

    public String getBadge() {
        return switch (this.statut) {
            case PLANIFIE -> "badge badge-planifie";
            case EN_EXECUTION -> "badge badge-execution";
            case ACHEVE -> "badge badge-acheve";
            case RESILIE -> "badge badge-annule";
            case NON_DU -> "badge badge-non-du";
            case EN_PASSATION -> "badge badge-passation";
            case EN_RESILIATION -> "badge badge-resiliation";
        };
    }
}
