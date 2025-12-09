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
    @ManyToOne
    private PlanifMarchesFournitures planning;
    @Transient
    private String codePlanning;
    private LocalDate dateReception;
    private String lieuReception;
    private double tauxExecution;
    private String commentaire;
}
