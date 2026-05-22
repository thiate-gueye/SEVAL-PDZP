package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "prestataires", schema = "prj")
public class Prestataires {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "reference", unique = true)
    private String reference;
    @Column(name = "sigle")
    private String sigle;
    @Column(name = "prestataire", nullable = false)
    private String prestataire;
    @ElementCollection(targetClass = Acquisitions.class)
    @Enumerated(EnumType.STRING)
    private List<Acquisitions> acquisitions = new ArrayList<>();
    private String contact;
    private String email;

}
