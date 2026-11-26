package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.activites.TypeMarches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MarchesRepo extends JpaRepository<Marches, Long> {

    @Query("SELECT m FROM Marches m WHERE m.typeMarche = ?1 AND m.zone IS NOT NULL AND m.tache.ptba.approuve = true")
    List<Marches> findAllByTypeMarcheAndZoneNotNull(TypeMarches typeMarche);
    List<Marches> findAllByTache(Taches tache);
    Marches findByCode(String code);
    @Query("SELECT m FROM Marches m WHERE m.typeMarche = ?1 AND m.tache.ptba.approuve = true")
    List<Marches> findAllByTypeMarcheConst(TypeMarches type);
    @Transactional
    @Modifying
    @Query("UPDATE Marches m SET m.statut = ?1 where m.id = ?2")
    void changeStatutMarche(StatutMarches statut, Long id);
    @Query("SELECT m FROM Marches m WHERE m.tache.ptba.approuve = true")
    List<Marches> findAllPTBApprouve();
}
