package com.gestion.app.model.activites;

import com.gestion.app.model.projet.Indicateurs;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "activites_indicateurs", schema = "act")
public class ActivitesIndicateurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Activites activite;
    @ManyToOne
    private Indicateurs indicateur;
    private double contribution=0;
}
