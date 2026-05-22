package com.gestion.app.model.projet;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sous_composantes", schema = "prj")
public class SousComposantes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    private String libelle;
    private Long budget;
    @Transient
    private Long idComp;
    @ManyToOne
    @JoinColumn(name = "composante_id")
    @JsonBackReference
    private Composantes composante;
}
