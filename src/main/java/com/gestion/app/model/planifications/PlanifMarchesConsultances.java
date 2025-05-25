package com.gestion.app.model.planifications;

import com.gestion.app.model.MarcheBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "planif_marches_consultances", schema = "mch")
public class PlanifMarchesConsultances {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false)
    private String reference;
    @Column(name = "designation", nullable = false)
    private String designation;

    @Column(name = "bailleur", nullable = false)
    private String bailleur;

    @Column(name = "budget")
    private Integer budget;

    @Column(name = "duree")
    private int duree;

    @Column(name = "demarrage")
    private String demarrage;

    @Column(name = "rom")
    private String rom;
    @Column(name = "provisoire")
    private String provisoire;

    @Column(name = "definitive")
    private String definitive;
}