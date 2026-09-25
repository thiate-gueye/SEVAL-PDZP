package com.gestion.app.repository.suivis;

import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.suivis.SuiviFormations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuiviFormationsRepo extends JpaRepository<SuiviFormations, Long> {
    List<SuiviFormations> findAllByPlanningId(Long id);
}
