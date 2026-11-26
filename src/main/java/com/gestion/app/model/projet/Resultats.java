package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "resultats", schema = "prj")
public class Resultats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true)
    private String code;
    private String niveau;
    private String libelle;
}
