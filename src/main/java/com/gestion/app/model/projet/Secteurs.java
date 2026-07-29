package com.gestion.app.model.projet;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.gestion.app.model.planifications.Associations;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "secteurs", schema = "prj")
public class Secteurs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "sigle", unique = true)
    private String sigle;
    private String designation;
    @Lob
    private String description;
    @OneToMany(mappedBy = "secteur", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Associations> associations = new ArrayList<>();
}
