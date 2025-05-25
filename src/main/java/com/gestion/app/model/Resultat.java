package com.gestion.app.model;

import com.gestion.app.model.suivis.MarcheConsultance;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "resultats", schema = "res")
public class Resultat {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "date_obtention", nullable = false)
    private LocalDate dateObtention;
    
    @Column(name = "indicateur_performance")
    private String indicateurPerformance;
    
    @Column(name = "valeur_cible")
    private String valeurCible;
    
    @Column(name = "valeur_obtenue")
    private String valeurObtenue;
    
    @Column(name = "pourcentage_realisation")
    private Double pourcentageRealisation;
    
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