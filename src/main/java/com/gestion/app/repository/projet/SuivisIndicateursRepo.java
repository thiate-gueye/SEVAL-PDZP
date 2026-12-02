package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.SuivisIndicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SuivisIndicateursRepo extends JpaRepository<SuivisIndicateurs, Long> {
    Optional<SuivisIndicateurs> findByIndicateurIdAndAnneeAndMois(Long indicateurId, int annee, int mois);
    List<SuivisIndicateurs> findByIndicateurIdAndAnneeOrderByMoisAsc(Long indicateurId, int annee);
}
