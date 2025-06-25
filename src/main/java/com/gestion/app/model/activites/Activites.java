package com.gestion.app.model.activites;

import com.gestion.app.model.projet.SousComposantes;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "activites", schema = "act")
public class Activites {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code", unique = true)
    private String code;
    @ManyToOne
    private SousComposantes sousComposante;
    @Transient
    private String codeSC;
    private TypeActivites type;
    private String libelle;

    public String getBadge(){
        if(this.type.equals(TypeActivites.MARCHE))
            return "badge badge-marche";
        else if (this.type.equals(TypeActivites.FORMATION))
            return "badge badge-formation";
        else
            return "badge";
    }
}
