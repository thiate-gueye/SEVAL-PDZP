package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "activites", schema = "act")
public class Activite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatutActivite statut = StatutActivite.PLANIFIEE;
    
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;
    
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;
    
    @Column(nullable = false)
    private BigDecimal budget;
    
    @Column(name = "lieu_execution")
    private String lieuExecution;
    
    @ManyToOne
    @JoinColumn(name = "responsable_id")
    private User responsable;
    
    public enum StatutActivite {
        PLANIFIEE,
        EN_COURS,
        TERMINEE,
        ANNULEE
    }
}