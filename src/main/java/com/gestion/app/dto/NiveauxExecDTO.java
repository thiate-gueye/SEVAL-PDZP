package com.gestion.app.dto;

import com.gestion.app.model.suivis.NiveauxExec;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NiveauxExecDTO {
    private Long id;
    private int annee;
    private int mois;
    private double taux;
    private Long suivi;
    public NiveauxExecDTO(NiveauxExec n) {
        this.id = n.getId();
        this.annee = n.getAnnee();
        this.mois = n.getMois();
        this.taux = n.getTaux();
        this.suivi = n.getSuivi().getId();
    }
}
