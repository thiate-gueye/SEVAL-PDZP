package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.PTBA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PTBARepo extends JpaRepository<PTBA, Long> {
    @Query("SELECT distinct p.annee FROM PTBA p ORDER BY annee DESC")
    List<Integer> getAllDates();

    List<PTBA> findAllByAnnee(int annee);

    @Query("SELECT sum(p.budget) FROM PTBA p, Activites a, SousComposantes sc WHERE p.activite.id=a.id AND a.sousComposante.id=sc.id AND sc.id=?1")
    Long getAllBudgetsBySousComposanteId(Long id);

    @Query("SELECT sum(p.budget) FROM PTBA p, Activites a, Composantes c WHERE p.activite.id=a.id AND a.composante.id=c.id AND c.id=?1")
    Long getAllBudgetsByComposanteId(Long id);

    @Transactional
    @Modifying
    @Query("UPDATE PTBA p SET p.approuve = true where p.id = ?1")
    void approuve(Long id);
}
