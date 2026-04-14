package com.gestion.app.dto;

import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Data
@ToString
public class SuiviMarchesTravauxDTO {
    private Long id;
    private LocalDate os;
    private String region;
    private String commune;
    private String village;
    private String codePlanning;
    private String typeInfrastructure;
    private double tauxExecution;
    private List<NiveauxExecDTO> niveauxExecs;

    public SuiviMarchesTravauxDTO(SuiviMarchesTravaux s) {
        this.id = s.getId();
        this.os = s.getPlanning().getMarche().getOrdreService();
        this.region = s.getPlanning().getMarche().getZone().getRegion();
        this.commune = s.getPlanning().getMarche().getZone().getCommune();
        this.village = s.getPlanning().getVillage();
        this.codePlanning = s.getPlanning().getCode();
        this.typeInfrastructure = s.getPlanning().getNature();
        this.tauxExecution = s.getTauxExecution();

        this.niveauxExecs = s.getNiveauxExecs().stream()
                .map(NiveauxExecDTO::new)
                .toList();
    }
}
