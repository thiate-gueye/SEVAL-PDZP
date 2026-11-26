package com.gestion.app.repository.suivis;

import com.gestion.app.model.suivis.NiveauxExec;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NiveauxExecRepo extends JpaRepository<NiveauxExec, Long> {

    @Query("SELECT ne FROM NiveauxExec ne WHERE ne.suivi.id = ?1")
    List<NiveauxExec> findAllByIdSuivi(Long id);

    @Query("SELECT max(ne.taux) FROM NiveauxExec ne WHERE ne.suivi.id = ?1")
    Double getTaux(Long id);
    Optional<NiveauxExec> findBySuiviIdAndAnneeAndMois(Long suiviId, int annee, int mois);
}
