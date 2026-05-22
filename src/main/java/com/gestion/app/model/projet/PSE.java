package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "pse", schema = "prj")
public class PSE {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private Results resultat;
    private String indicateur;
    private String description;
    private int anneeRef;
    private double valeurRef;
    private double objectifProjet;
    private String source;
    private String methode;
    private String frequence;
    private String responsable;
    public String getBadge(){
        switch (this.resultat.getNiveau()){
            case "PRODUIT" -> {
                return "badge badge-produit";
            }
            case "EFFET" -> {
                return "badge badge-effet";
            }
            default -> {
                return "badge";
            }
        }
    }
}
