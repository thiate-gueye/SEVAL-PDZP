package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.Associations;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PlanifMarchesTravauxRepo extends JpaRepository<PlanifMarchesTravaux, Long> {

    @Query("SELECT pmt.statut FROM PlanifMarchesTravaux pmt WHERE pmt.marche.id = ?1")
    List<StatutPlanning> getAllStatut(Long idMarche);
    PlanifMarchesTravaux findByCode(String code);
    @Transactional
    @Modifying
    @Query("UPDATE PlanifMarchesTravaux pmt SET pmt.statut = ?1 where pmt.id = ?2")
    void changeStatutPlanning(StatutPlanning statut, Long id);

    @Query("SELECT  pmt FROM PlanifMarchesTravaux pmt WHERE pmt.id NOT IN (SELECT DISTINCT smt.planning.id FROM SuiviMarchesTravaux smt)")
    List<PlanifMarchesTravaux> newPlanifMT();

    @Query("SELECT  pmt.association FROM PlanifMarchesTravaux pmt WHERE pmt.id =?1")
    Associations findAssociationByPlanningId(Long id);

    @Query("SELECT pmt FROM PlanifMarchesTravaux pmt WHERE pmt.association IS NULL")
    List<PlanifMarchesTravaux> findAssociationsTravaux();
    @Transactional
    @Modifying
    @Query("UPDATE PlanifMarchesTravaux pmt SET pmt.association=NULL WHERE pmt.association.id = ?1")
    void rasPlanningsByIdAssociation(Long id);
}
