package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "resultats", schema = "prj")
public class Resultats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    @ManyToOne
    private SousComposantes sousComposante;
    @Transient
    private String codeSC;
    @ManyToOne
    private Objectifs objectif;
    @Transient
    private String codeObj;
    private String niveau;
    private String libelle;

    public String getBadge(){
        if(this.niveau.equals("PRODUIT"))
            return "badge badge-produit";
        else if (this.niveau.equals("EFFET"))
            return "badge badge-effet";
        else
            return "badge";
    }
}
