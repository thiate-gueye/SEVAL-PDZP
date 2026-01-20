package com.gestion.app.model.activites;

import com.gestion.app.model.projet.CRM;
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
    private CRM crm;
    private double contribution=0;
}
