package com.gestion.app.model.activites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.NumberFormat;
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
    @ManyToOne
    private Activites activite;
    @Transient
    private String codeActivite;
    private String description;
    private int montant;
    private String partiesAssocies;
    private List<Bailleurs> financements;

    public String formatNumber() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        return format.format(this.montant);
    }
}
