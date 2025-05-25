package com.gestion.app.model.suivis;

import com.gestion.app.model.MarcheBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "marches_consultances", schema = "mch")
public class MarcheConsultance extends MarcheBase {
    
    @Column(name = "type_consultation", nullable = false)
    private String typeConsultation;
    
    @Column(name = "expert_principal")
    private String expertPrincipal;
    
    @Column(name = "nombre_experts")
    private Integer nombreExperts;
    
    @Column(name = "livrables", columnDefinition = "TEXT")
    private String livrables;
}