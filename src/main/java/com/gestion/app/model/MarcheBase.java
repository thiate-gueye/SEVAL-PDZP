package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@MappedSuperclass
public abstract class MarcheBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String reference;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatutMarche statut = StatutMarche.NON_DU;
    
    @Column(nullable = false)
    private BigDecimal montant;
    
    @Column(name = "date_debut")
    private LocalDate dateDebut;
    
    @Column(name = "date_fin")
    private LocalDate dateFin;
    
    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation = LocalDate.now();
    
    @ManyToOne
    @JoinColumn(name = "responsable_id")
    private User responsable;
    
    public enum StatutMarche {
        NON_DU,             // Non dû
        EN_COURS_PASSATION, // En cours de passation
        EN_COURS_EXECUTION, // En cours d'exécution
        TERMINE,            // Terminé
        EN_COURS_RESILIATION // En cours de résiliation
    }
}