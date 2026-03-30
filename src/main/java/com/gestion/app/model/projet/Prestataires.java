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
    private TypePrestataires type;
    @Column(name = "sigle")
    private String sigle;
    @Column(name = "prestataire", nullable = false)
    private String prestataire;
    private String contact;
    private String email;

}
