package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Indicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndicateursRepo extends JpaRepository<Indicateurs,Long> {

    Indicateurs findByCode(String id);
}
