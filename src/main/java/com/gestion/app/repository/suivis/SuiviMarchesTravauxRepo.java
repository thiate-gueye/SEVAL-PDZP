package com.gestion.app.repository.suivis;

import com.gestion.app.model.suivis.NiveauxExec;
import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SuiviMarchesTravauxRepo extends JpaRepository<SuiviMarchesTravaux, Long> {

    @Query("SELECT smt FROM SuiviMarchesTravaux smt, NiveauxExec ne WHERE smt.id = ne.suivi.id")
    List<SuiviMarchesTravaux> findAllByAnnee(int annee);

    @Query("SELECT distinct ne.annee FROM NiveauxExec ne ORDER BY annee DESC")
    List<Integer> getAllDates();

    @Query("SELECT smt.id FROM SuiviMarchesTravaux smt WHERE smt.planning.id = ?1")
    List<Long> findAllByIdPlanning(Long id);

    @Query("SELECT DISTINCT z.region FROM SuiviMarchesTravaux smt, PlanifMarchesTravaux pmt, Marches m, ZonesInterventions z" +
            " WHERE smt.planning.id = pmt.id AND pmt.marche.id=m.id AND m.zone.id=z.id")
    List<String> findAllRegions();
    @Modifying
    @Transactional
    @Query("UPDATE SuiviMarchesTravaux smt SET smt.tauxExecution = ?2 WHERE smt.id = ?1")
    void changeTaux(Long idSuivi, Double taux);
}
