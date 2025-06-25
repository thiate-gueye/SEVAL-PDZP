package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Resultats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResultatsRepo extends JpaRepository<Resultats,Long> {

    Resultats findByCode(String code);
}
