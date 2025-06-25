package com.gestion.app.model.projet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "composantes", schema = "prj")
public class Composantes {
    @Id
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private String libelle;
}
