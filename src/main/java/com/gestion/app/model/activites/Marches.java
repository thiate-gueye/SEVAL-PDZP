package com.gestion.app.model.activites;

import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.ZonesInterventions;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.util.Locale;

@Data
@Entity
@Table(name = "marches", schema = "act")
public class Marches {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true)
    private String code;
    @ManyToOne
    private Activites activite;
    @Transient
    private String codeActivite;
    private String designation;
    private TypeMarches typeMarche;
    private String modePassation;
    private String delaisExecution;
    private double montantEstime;
    private double montantReel;
    @ManyToOne
    private Prestataires prestataire;
    @Transient
    private String codePresta;
    @ManyToOne
    private ZonesInterventions zone;
    @Transient
    private String codeZone;
    private String sourceFinancement;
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
}
