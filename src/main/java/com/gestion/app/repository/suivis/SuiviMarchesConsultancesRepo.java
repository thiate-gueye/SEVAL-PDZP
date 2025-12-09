package com.gestion.app.repository.suivis;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuiviMarchesConsultancesRepo extends JpaRepository<SuiviMarchesConsultances, Long> {
    SuiviMarchesConsultances findByPlanning(PlanifMarchesConsultances planning);
}
