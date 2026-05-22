package com.gestion.app.model.activites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Data
@Entity
@Table(name = "ptba", schema = "act")
@AllArgsConstructor
@NoArgsConstructor
public class PTBA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    @ManyToOne
    private Activites activite;
    @Transient
    private String codeActivite;
    private String description;
    private int budget;
    private String partiesAssocies;
    private List<Bailleurs> financements;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    @Transient
    private Long duree;
    private int annee;
    private TypeActivites type;
    private Categories categorie;
    @OneToMany(mappedBy = "ptba")
    private List<Taches> taches;

    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }
}
