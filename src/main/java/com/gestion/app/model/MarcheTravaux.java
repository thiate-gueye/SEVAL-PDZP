package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "marches_travaux", schema = "mch")
public class MarcheTravaux extends MarcheBase {
    
    @Column(name = "lieu_execution", nullable = false)
    private String lieuExecution;
    
    @Column(name = "type_travaux", nullable = false)
    private String typeTravaux;
    
    @Column(name = "superficie")
    private Double superficie;
    
    @Column(name = "duree_garantie")
    private Integer dureeGarantie; // en mois
}