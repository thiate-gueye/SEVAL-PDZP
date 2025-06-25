package com.gestion.app.model.projet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "objectifs", schema = "prj")
public class Objectifs {
    @Id
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private String libelle;
}
