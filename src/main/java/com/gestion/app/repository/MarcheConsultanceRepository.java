package com.gestion.app.repository;

import com.gestion.app.model.MarcheBase.StatutMarche;
import com.gestion.app.model.suivis.MarcheConsultance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MarcheConsultanceRepository extends JpaRepository<MarcheConsultance, Long> {
    List<MarcheConsultance> findByStatut(StatutMarche statut);
    List<MarcheConsultance> findByResponsableId(Long responsableId);
    List<MarcheConsultance> findTop5ByOrderByDateCreationDesc();
}