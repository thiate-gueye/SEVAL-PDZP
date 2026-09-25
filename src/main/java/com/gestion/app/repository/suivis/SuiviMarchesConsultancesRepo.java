package com.gestion.app.repository.suivis;


import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SuiviMarchesConsultancesRepo extends JpaRepository<SuiviMarchesConsultances, Long> {
    List<SuiviMarchesConsultances> findAllByPlanningId(Long id);
    @Query("SELECT smc.dateReelle FROM SuiviMarchesConsultances smc WHERE smc.planning.id=?1 and smc.etape=?2")
    LocalDate findDateByEtape(Long planID, String etape);
    @Query("SELECT smc FROM SuiviMarchesConsultances smc WHERE smc.dateReelle IS NULL")
    List<SuiviMarchesConsultances> findMarchesEnCours();
    @Query("SELECT smc FROM SuiviMarchesConsultances smc WHERE smc.dateReelle IS NOT NULL")
    List<SuiviMarchesConsultances> findMarchesRealises();
}
