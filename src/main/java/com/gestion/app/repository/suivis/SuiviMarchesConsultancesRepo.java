package com.gestion.app.repository.suivis;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.suivis.StatutEcarts;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SuiviMarchesConsultancesRepo extends JpaRepository<SuiviMarchesConsultances, Long> {
    List<SuiviMarchesConsultances> findByPlanning(PlanifMarchesConsultances planning);
    @Query("SELECT smc.dateReelle FROM SuiviMarchesConsultances smc WHERE smc.planning.id=?1 and smc.etape=?2")
    LocalDate findDateByEtape(Long planID, String etape);
    @Query("SELECT smc FROM SuiviMarchesConsultances smc WHERE smc.dateReelle IS NULL")
    List<SuiviMarchesConsultances> findMarchesEnCours();
    @Query("SELECT smc FROM SuiviMarchesConsultances smc WHERE smc.dateReelle IS NOT NULL")
    List<SuiviMarchesConsultances> findMarchesRealises();
}
