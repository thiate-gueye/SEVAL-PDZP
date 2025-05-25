package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "marches_fournitures" , schema = "mch")
public class MarcheFournitures extends MarcheBase {
    
    @Column(name = "lieu_livraison", nullable = false)
    private String lieuLivraison;
    
    @Column(name = "date_livraison")
    private LocalDate dateLivraison;
    
    @Column(name = "quantite")
    private Integer quantite;
    
    @Column(name = "duree_garantie")
    private Integer dureeGarantie; // en mois
    
    @Column(name = "fournisseur")
    private String fournisseur;
}