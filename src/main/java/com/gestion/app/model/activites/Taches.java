package com.gestion.app.model.activites;

import com.gestion.app.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "taches", schema = "act")
@AllArgsConstructor
@NoArgsConstructor
public class Taches {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    @ManyToOne
    private PTBA ptba;
    @Transient
    private Long codePTBA;
    private boolean suivi;
    private TypeActivites type;
    private int taux;
    private String resultat;
    private String tache;
    private int budget;
    @ManyToOne
    private User responsable;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    public String formatBudget() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.budget);
    }
}
