package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.projet.CiblesIndicateurs;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "suivi_marches_travaux", schema = "mch")
public class SuiviMarchesTravaux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private PlanifMarchesTravaux planning;
    @Transient
    private String codePlanning;
    private double tauxExecution=0.0;
    @OneToMany(mappedBy = "suivi")
    private List<NiveauxExec> niveauxExecs;
    /*
    @Table(
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"planification_id", "annee", "mois"}
        )
    }
)
     */
}
