package com.gestion.app.repository;

import com.gestion.app.model.MarcheBase.StatutMarche;
import com.gestion.app.model.MarcheFournitures;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MarcheFournituresRepository extends JpaRepository<MarcheFournitures, Long> {
    List<MarcheFournitures> findByStatut(StatutMarche statut);
    List<MarcheFournitures> findByResponsableId(Long responsableId);
    List<MarcheFournitures> findTop5ByOrderByDateCreationDesc();
}