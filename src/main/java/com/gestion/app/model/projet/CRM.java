package com.gestion.app.model.projet;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "crm", schema = "prj")
public class CRM {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    @ManyToOne
    @JoinColumn(unique = true)
    private PSE pse;
    @OneToMany(mappedBy = "crm")
    private List<CiblesIndicateurs> ciblesIndicateurs;
}
