package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanifMarchesTravauxRepo extends JpaRepository<PlanifMarchesTravaux, Long> {
}
