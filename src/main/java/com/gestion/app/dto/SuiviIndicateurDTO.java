package com.gestion.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuiviIndicateurDTO {
    private Long indicateurId;
    private int annee;
    private int mois;
    private int valeur;
}
