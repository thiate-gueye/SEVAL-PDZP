package com.gestion.app.model.projet;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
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
    private Results resultat;
    private String indicateur;
    private CategoriesInd categorie;
    private int objectifProjet;
    private String source;
    private String methode;
    private String frequence;
    private String responsable;
    @Enumerated(EnumType.STRING)
    @Column(name = "mode_suivi")
    private ModeSuiviIndicateur modeSuivi = ModeSuiviIndicateur.MANUEL;

    public ModeSuiviIndicateur getModeSuivi() {
        return modeSuivi == null ? ModeSuiviIndicateur.MANUEL : modeSuivi;
    }
    @OneToMany(mappedBy = "indicateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<SuivisIndicateurs> suivis = new ArrayList<>();

    public String getBadge() {
        return switch (this.categorie) {
            case FOURNITURES -> "badge-fournitures";
            case TRAVAUX -> "badge-travaux";
            case CONSULTANCES -> "badge-consultances";
            case FORMATIONS, ATELIERS ->  "badge badge-formation";
        };
    }
}
