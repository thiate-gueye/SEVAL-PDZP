package com.gestion.app.model.projet;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Data
@Table(name = "composantes", schema = "prj")
public class Composantes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private String libelle;
    @Lob
    private String description;
    private Long budget=0L;
    @OneToMany(mappedBy = "composante", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<SousComposantes> sousComposantes = new ArrayList<>();

    public Long sumBudgetSC(){
        Long budget = 0L;
        for (SousComposantes sc : this.getSousComposantes()) {
            budget+=sc.getBudget();
        }
        return budget;
    }
}
