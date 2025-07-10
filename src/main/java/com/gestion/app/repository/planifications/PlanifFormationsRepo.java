package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifFormations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanifFormationsRepo extends JpaRepository<PlanifFormations, Long> {
}
