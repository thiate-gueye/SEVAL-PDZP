package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "formations", schema = "act")
public class Formation extends Activite {
    
    @Column(name = "formateur")
    private String formateur;
    
    @Column(name = "nombre_participants")
    private Integer nombreParticipants;
    
    @Column(name = "objectifs", columnDefinition = "TEXT")
    private String objectifs;
    
    @Column(name = "materiel", columnDefinition = "TEXT")
    private String materiel;
    
    @Column(name = "certification")
    private Boolean certification = false;
}