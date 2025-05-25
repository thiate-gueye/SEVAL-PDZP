package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface PlanifMarchesConsultancesRepository extends JpaRepository<PlanifMarchesConsultances, Long> {
    List<PlanifMarchesConsultances> findByReference(String reference);
    List<PlanifMarchesConsultances> findTop5ByOrderByDemarrageDesc();
}