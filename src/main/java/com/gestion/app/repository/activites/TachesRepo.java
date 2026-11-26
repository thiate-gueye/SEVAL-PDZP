package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.PTBA;
import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.activites.TypeActivites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TachesRepo extends JpaRepository<Taches, Long> {
    @Query("SELECT t FROM Taches  t WHERE t.ptba.approuve = true AND t.type = ?1 AND t.suivi = ?2")
    List<Taches> findAllByTypeAndSuivi(TypeActivites type, boolean suivi);
}
