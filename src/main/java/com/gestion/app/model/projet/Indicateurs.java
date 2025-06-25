package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "indicateurs", schema = "prj")
public class Indicateurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    @ManyToOne
    private Resultats resultat;
    @Transient
    private String codeResult;
    private String libelle;
    private String description;
    private String source_verification;
    private String frequence_suivi;
    @OneToMany(mappedBy = "indicateur")
    private List<CiblesIndicateurs> ciblesIndicateurs;
}
