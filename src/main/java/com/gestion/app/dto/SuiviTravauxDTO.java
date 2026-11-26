package com.gestion.app.dto;

import com.gestion.app.model.planifications.StatutPlanning;
import lombok.Data;

import java.util.List;

@Data
public class SuiviTravauxDTO {
    private Long id;
    private Long planningId;
    private String code;
    private String prestataire;
    private String titre;
    private String commune;
    private String village;
    private String infrastructure;
    private String statut;
    private double nombre;
    private double tauxExecution;
    private List<NiveauxExecDTO> niveaux;
}
