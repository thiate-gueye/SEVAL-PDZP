package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "resultats", schema = "prj")
public class Resultats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @ManyToOne
    @JoinColumn(unique = true)
    private Indicateurs indicateur;
    @Transient
    private String codeInd;
    private String source;
    private String methode;
    private String frequence;
    private String responsable;
}
