package com.gestion.app.repository;

import com.gestion.app.model.MarcheBase.StatutMarche;
import com.gestion.app.model.MarcheTravaux;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MarcheTravauxRepository extends JpaRepository<MarcheTravaux, Long> {
    List<MarcheTravaux> findByStatut(StatutMarche statut);
    List<MarcheTravaux> findByResponsableId(Long responsableId);
}