package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Composantes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComposantesRepo extends JpaRepository<Composantes,Long> {
    Composantes findByCode(String code);
}
