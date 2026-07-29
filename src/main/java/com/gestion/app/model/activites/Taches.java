package com.gestion.app.model.activites;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.app.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "taches", schema = "act")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Taches {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    @ManyToOne
    @JoinColumn(name = "ptba_id")
    private PTBA ptba;
    @Transient
    private Long codePTBA;
    @OneToOne(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private SuiviPTBA suiviTache;
    @OneToOne(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private Marches marche;
    private boolean suivi;
    private TypeActivites type;
    private int taux;
    private String resultat;
    private String tache;
    private int budget;
    private String responsable;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }
}
