package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.activites.SuiviPTBA;
import com.gestion.app.model.activites.Taches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SuiviPTBARepo extends JpaRepository<SuiviPTBA, Long> {
    List<SuiviPTBA> findAllByTache(Taches tache);
    @Query("SELECT sp FROM SuiviPTBA sp WHERE sp.tache.ptba.approuve = true AND sp.annee = ?1")
    List<SuiviPTBA> findAllByAnnee(int annee);

    @Transactional
    @Modifying
    @Query("UPDATE SuiviPTBA sp SET sp.statut = ?1, sp.commentaire= ?2, sp.dateRealise = ?3 where sp.id = ?4")
    void achevementSuivi(StatutPTBA statut, String commentaire, LocalDate dateRealise, Long id);

    @Transactional
    @Modifying
    @Query("UPDATE SuiviPTBA sp SET sp.statut = ?1, sp.commentaire= ?2 where sp.id = ?3")
    void achevementSuivi(StatutPTBA statut, String commentaire, Long id);


    @Query("SELECT sp.id FROM SuiviPTBA sp where sp.tache.id = ?1")
    Long getIdSuiviByIdTache( Long id);

    @Query("SELECT distinct sp.annee FROM SuiviPTBA sp ORDER BY annee DESC")
    List<Integer> getAllDates();
}
