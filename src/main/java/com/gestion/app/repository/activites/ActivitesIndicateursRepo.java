package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.ActivitesIndicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivitesIndicateursRepo extends JpaRepository<ActivitesIndicateurs, Long> {
}
