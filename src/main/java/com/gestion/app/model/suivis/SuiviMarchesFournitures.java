package com.gestion.app.model.suivis;

import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Data
@Entity
@Table(name = "suivi_marches_fournitures", schema = "mch")
public class SuiviMarchesFournitures {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true, nullable = false)
    private String code;
    @ManyToOne
    private PlanifMarchesFournitures planning;
    @Transient
    private String codePlanning;
    private double quantite;
    private LocalDate dateReception;
    private String lieuReception;
    private String mois;
    private double tauxExecution;
    private int annee;
    private String commentaire;

    public String formatQuantite() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.quantite);
    }
}
