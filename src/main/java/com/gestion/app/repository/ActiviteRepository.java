package com.gestion.app.repository;

import com.gestion.app.model.Activite;
import com.gestion.app.model.Activite.StatutActivite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ActiviteRepository extends JpaRepository<Activite, Long> {
    List<Activite> findByStatut(StatutActivite statut);
    List<Activite> findByResponsableId(Long responsableId);
    List<Activite> findTop5ByOrderByDateDebutDesc();
    
    @Query("SELECT COUNT(a) FROM Activite a WHERE TYPE(a) = Formation")
    long countByType(String type);
}