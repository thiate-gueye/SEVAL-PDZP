package com.gestion.app.model.activites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "suivi_ptba", schema = "act")
@AllArgsConstructor
@NoArgsConstructor
public class SuiviPTBA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Taches tache;
    private StatutPTBA statut = StatutPTBA.NON_DU;
    private String commentaire;

    public SuiviPTBA(Taches th) {
        this.tache = th;
    }

    public String getBadge() {
        return switch (this.statut) {
            case EN_COURS -> "badge badge-passation";
            case REALISEE -> "badge badge-acheve";
            case REPORTEE -> "badge badge-annule";
            case NON_DU -> "badge badge-non-du";
        };
    }
}
