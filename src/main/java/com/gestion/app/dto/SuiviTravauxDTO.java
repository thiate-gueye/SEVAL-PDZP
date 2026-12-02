package com.gestion.app.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SuiviTravauxDTO {
    private Long id;
    private LocalDate ordreService;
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
