package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.ActivitesIndicateurs;
import com.gestion.app.model.projet.CRM;
import com.gestion.app.model.projet.IndicateursDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ActivitesIndicateursRepo extends JpaRepository<ActivitesIndicateurs, Long> {

    @Query("SELECT new com.gestion.app.model.projet.IndicateursDTO(c.pse.code, c.pse.indicateur) FROM ActivitesIndicateurs ai JOIN CRM c ON c.id=ai.crm.id WHERE ai.activite.id = ?1")
    List<IndicateursDTO>  findIndicateursByActiviteId(Long id);
    ActivitesIndicateurs findByActiviteAndCrm(Activites activites, CRM crm);

    @Modifying
    @Transactional
    @Query("DELETE FROM ActivitesIndicateurs ai  WHERE ai.activite.id = ?1")
    void deleteAllByActiviteId(Long id);
}
