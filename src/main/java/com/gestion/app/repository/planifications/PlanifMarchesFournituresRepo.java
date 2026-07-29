package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.Associations;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PlanifMarchesFournituresRepo extends JpaRepository<PlanifMarchesFournitures, Long> {
    PlanifMarchesFournitures findByCode(String code);
    @Query("SELECT pmf.statut FROM PlanifMarchesFournitures pmf WHERE pmf.marche.id = ?1")
    List<StatutPlanning> getAllStatut(Long idMarche);
    @Query("SELECT  pmf.association FROM PlanifMarchesFournitures pmf WHERE pmf.id =?1")
    Associations findAssociationByPlanningId(Long id);
    @Query("SELECT pmf FROM PlanifMarchesFournitures pmf WHERE pmf.association IS NULL")
    List<PlanifMarchesFournitures> findAssociationsBiens();
    @Transactional
    @Modifying
    @Query("UPDATE PlanifMarchesFournitures pmf SET pmf.association=NULL WHERE pmf.association.id = ?1")
    void rasPlanningsByIdAssociation(Long id);
}
