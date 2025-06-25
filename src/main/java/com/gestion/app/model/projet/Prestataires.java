package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "prestataires", schema = "prj")
public class Prestataires {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "reference", unique = true)
    private String reference;
    @Column(name = "type",  nullable = false)
    private String type;
    @Column(name = "sigle")
    private String sigle;
    @Column(name = "prestataire", nullable = false)
    private String prestataire;

    public String getBadge(){
        return switch (this.type) {
            case "CONSULTANT" -> "badge badge-consultant";
            case "FOURNISSEUR" -> "badge badge-fournisseur";
            case "MAÎTRE D'ŒUVRE" -> "badge badge-maitre";
            case "MAÎTRE D'ŒUVRE/FOURNISSEUR" -> "badge badge-maitre-fournis";
            default -> "badge";
        };
    }
}
