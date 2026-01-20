package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.util.Locale;

@Data
@Entity
@Table(name = "cibles_indicateurs", schema = "prj")
public class CiblesIndicateurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @ManyToOne
    private CRM crm;
    private int annee;
    private double valeur;
    public CiblesIndicateurs(){}
    public CiblesIndicateurs(CRM crm, int annee, double valeur) {
        this.crm=crm;
        this.annee=annee;
        this.valeur=valeur;
    }

    public String formatNumber() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.valeur);
    }
}
