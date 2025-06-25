package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.SousComposantes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface SousComposantesRepo extends JpaRepository<SousComposantes, Long> {
    SousComposantes findByCode(String code);
}
