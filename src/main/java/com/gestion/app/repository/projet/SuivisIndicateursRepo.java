package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.SuivisIndicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuivisIndicateursRepo extends JpaRepository<SuivisIndicateurs, Long> {
}
