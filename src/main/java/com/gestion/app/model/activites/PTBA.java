package com.gestion.app.model.activites;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.app.model.projet.ZonesInterventions;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "ptba", schema = "act")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PTBA {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    @ManyToOne
    private Activites activite;
    @Transient
    private String codeActivite;
    private String region;
    private String description;
    private Long budget;
    private String partiesAssocies;
    private List<Bailleurs> financements;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    @Transient
    private Long duree;
    private int annee;
    private boolean approuve;
    private TypeActivites type;
    private Categories categorie;
    @OneToMany(mappedBy = "ptba", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Taches> taches = new ArrayList<>();
    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }
}
