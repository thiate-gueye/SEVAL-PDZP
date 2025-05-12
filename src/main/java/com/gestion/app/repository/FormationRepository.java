package com.gestion.app.repository;

import com.gestion.app.model.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, Long> {
    List<Formation> findByCertification(boolean certification);
    List<Formation> findByFormateur(String formateur);
    long countByFormateur(String formateur);
}