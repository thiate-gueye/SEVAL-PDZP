package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sous_composantes", schema = "prj")
public class SousComposantes {
    @Id
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private String libelle;
    @ManyToOne
    private Composantes composante;
}
