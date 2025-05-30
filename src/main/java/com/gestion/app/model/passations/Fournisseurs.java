package com.gestion.app.model.passations;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "fournisseurs", schema = "ppm")
public class Fournisseurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "reference", unique = true)
    private String reference;
    @Column(name = "sigle")
    private String sigle;
    @Column(name = "fournisseur", nullable = false)
    private String fournisseur;
}
