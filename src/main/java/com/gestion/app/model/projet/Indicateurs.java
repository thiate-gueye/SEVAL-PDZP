package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "indicateurs", schema = "prj")
public class Indicateurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private Results resultat;
    private String libelle;
    private String description;
    @OneToMany(mappedBy = "indicateur")
    private List<CiblesIndicateurs> ciblesIndicateurs;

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
