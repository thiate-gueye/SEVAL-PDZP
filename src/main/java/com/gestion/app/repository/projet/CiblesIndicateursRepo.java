package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.CiblesIndicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CiblesIndicateursRepo extends JpaRepository<CiblesIndicateurs, Long> {

    @Query("SELECT ci FROM CiblesIndicateurs ci where ci.indicateur.id = ?1 and ci.annee = ?2")
    CiblesIndicateurs findCibleByIndicateurAndAnnee(Long id, int annee);
}
