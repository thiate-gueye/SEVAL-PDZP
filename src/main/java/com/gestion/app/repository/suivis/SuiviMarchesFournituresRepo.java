package com.gestion.app.repository.suivis;

import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuiviMarchesFournituresRepo extends JpaRepository<SuiviMarchesFournitures, Long> {
    List<SuiviMarchesFournitures> findAllByPlanningId(Long id);
}
