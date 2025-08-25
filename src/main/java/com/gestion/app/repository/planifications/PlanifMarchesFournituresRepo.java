package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanifMarchesFournituresRepo extends JpaRepository<PlanifMarchesFournitures, Long> {
    PlanifMarchesFournitures findByCode(String code);
    @Query("SELECT pmf.statut FROM PlanifMarchesFournitures pmf WHERE pmf.marche.id = ?1")
    List<StatutPlanning> getAllStatut(Long idMarche);
}
