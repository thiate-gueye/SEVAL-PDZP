package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Repository
public interface PlanifMarchesConsultancesRepo extends JpaRepository<PlanifMarchesConsultances, Long> {
    PlanifMarchesConsultances findByCode(String code);
    List<PlanifMarchesConsultances> findTop5ByOrderByDpdDesc();

    @Query("SELECT pmc.statut FROM PlanifMarchesConsultances pmc WHERE pmc.marche.id = ?1")
    List<StatutPlanning> getAllStatut(Long idMarche);

    @Transactional
    @Modifying
    @Query("UPDATE PlanifMarchesConsultances pmc SET pmc.statut = ?1 where pmc.id = ?2")
    void changeStatutPlanning(StatutPlanning statut, Long id);
}