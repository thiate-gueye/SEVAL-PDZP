package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Marches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarchesRepo extends JpaRepository<Marches, Long> {
}
