package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Activites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivitesRepo extends JpaRepository<Activites, Long> {
}
