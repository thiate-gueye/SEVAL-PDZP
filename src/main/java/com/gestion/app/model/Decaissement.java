package com.gestion.app.model;

import com.gestion.app.model.suivis.MarcheConsultance;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "decaissements", schema = "dec")
public class Decaissement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String reference;
    
    @Column(nullable = false)
    private BigDecimal montant;
    
    @Column(name = "date_decaissement", nullable = false)
    private LocalDate dateDecaissement;
    
    @Column(name = "type_depense", nullable = false)
    private String typeDepense;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "responsable_id")
    private User responsable;
    
    @ManyToOne
    @JoinColumn(name = "activite_id")
    private Activite activite;
    
    @ManyToOne
    @JoinColumn(name = "marche_travaux_id")
    private MarcheTravaux marcheTravaux;
    
    @ManyToOne
    @JoinColumn(name = "marche_fournitures_id")
    private MarcheFournitures marcheFournitures;
    
    @ManyToOne
    @JoinColumn(name = "marche_consultance_id")
    private MarcheConsultance marcheConsultance;
}