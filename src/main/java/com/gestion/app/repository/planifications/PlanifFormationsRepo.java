package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PlanifFormationsRepo extends JpaRepository<PlanifFormations, Long> {
    @Transactional
    @Modifying
    @Query("UPDATE PlanifFormations pf SET pf.statut = ?1 where pf.id = ?2")
    void changeStatutPlanning(StatutPlanning statut, Long id);

    @Query("SELECT sum(pf.budget) FROM PlanifFormations pf WHERE pf.tache.id = ?1")
    Integer getAllBudget(Long tache_id);

    @Query("SELECT DISTINCT pf.statut FROM PlanifFormations pf WHERE pf.tache.id = ?1")
    List<StatutPlanning> getAllStatutPlanning(Long idTache);
}
