package com.gestion.app.model.passations;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "suivi_passation", schema = "ppm")
public class SuiviPPM {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "etape", nullable = false)
    private String etape;
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(name = "date_prevu")
    private LocalDate datePrevue;
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(name = "date_reelle")
    private LocalDate dateReelle;
    @Column(name = "commentaire")
    private LocalDate commentaire;
    @ManyToOne
    private PPM passation;


    /*
    public StatutPassation calculerStatut(List<SuiviPPM> etapes) {
        Set<TypeEtape> faites = etapes.stream()
                .filter(e -> e.getDateReelle() != null)
                .map(SuiviPPM::getEtape)
                .collect(Collectors.toSet());

        if (faites.contains(TypeEtape.CAUTION_LEVEE)) return StatutPassation.TERMINE;
        if (faites.contains(TypeEtape.EXECUTION)) return StatutPassation.EXECUTION;
        if (faites.contains(TypeEtape.ATTRIBUTION_DEFINITIVE)) return StatutPassation.ATTRIBUTION_DEFINITIVE;
        if (faites.contains(TypeEtape.ATTRIBUTION_PROVISOIRE)) return StatutPassation.ATTRIBUTION_PROVISOIRE;
        if (faites.contains(TypeEtape.EVALUATION)) return StatutPassation.EVALUATION;
        if (faites.contains(TypeEtape.OUVERTURE_PLIS)) return StatutPassation.OUVERTURE;
        if (faites.contains(TypeEtape.PUBLICATION)) return StatutPassation.PUBLICATION;

        return StatutPassation.PLANIFIE;
    } */

}
