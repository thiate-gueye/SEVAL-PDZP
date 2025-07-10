package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.ActivitesIndicateurs;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.IndicateursDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ActivitesIndicateursRepo extends JpaRepository<ActivitesIndicateurs, Long> {

    @Query("SELECT new com.gestion.app.model.projet.IndicateursDTO(i.code, i.libelle) FROM ActivitesIndicateurs ai JOIN ai.indicateur i WHERE ai.activite.id = ?1")
    List<IndicateursDTO>  findIndicateursByActiviteId(Long id);
    ActivitesIndicateurs findByActiviteAndIndicateur(Activites activites, Indicateurs indicateurs);

    @Modifying
    @Transactional
    @Query("DELETE FROM ActivitesIndicateurs ai  WHERE ai.activite.id = ?1")
    void deleteAllByActiviteId(Long id);
}
