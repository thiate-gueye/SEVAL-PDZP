package com.gestion.app.model.planifications;

import com.gestion.app.model.activites.Marches;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "planning_marches_travaux", schema = "mch")
public class PlanifMarchesTravaux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private Marches marche;
    private String village;
    private String nature;
    private double quantite;
}
