package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.util.Locale;

@Table(name = "zones_interventions", schema = "prj")
@Entity
@Data
public class ZonesInterventions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "region", nullable = false)
    private String region;
    @Column(name = "departement", nullable = false)
    private String departement;
    @Column(name = "arrondissement", nullable = false)
    private String arrondissement;
    @Column(name = "commune", unique = true, nullable = false)
    private String commune;
    @Column(name = "nbre_localite")
    private Double nbreLocalite;
    @Column(name = "nbre_menage")
    private Double nbreMenage;
    @Column(name = "nbre_homme")
    private Double nbreHomme;
    @Column(name = "nbre_femme")
    private Double nbreFemme;
    @Column(name = "nbre_jeune")
    private Double nbreJeune;

    public String formatNumber(Number nombre) {
        if(nombre == null)
            return "";
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(nombre);
    }
}
