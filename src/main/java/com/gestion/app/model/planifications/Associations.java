package com.gestion.app.model.planifications;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.app.model.projet.Secteurs;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "associations", schema = "mch")
public class Associations {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "secteur_id")
    @JsonBackReference
    private Secteurs secteur;
    @Transient
    private Long idSecteur;
    private int prevu;
    private int reel;

    @OneToMany(mappedBy = "association")
    @JsonManagedReference
    private List<PlanifMarchesTravaux> planifTravaux = new ArrayList<>();

    @OneToMany(mappedBy = "association")
    @JsonManagedReference
    private List<PlanifMarchesFournitures> planifFournitures = new ArrayList<>();

}
