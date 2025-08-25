package com.gestion.app.repository.suivis;

import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuiviMarchesTravauxRepo extends JpaRepository<SuiviMarchesTravaux, Long> {

    @Query("SELECT max(smt.tauxExecution) FROM SuiviMarchesTravaux smt WHERE smt.planning.id = ?1")
    Double getTaux(Long id);
}
