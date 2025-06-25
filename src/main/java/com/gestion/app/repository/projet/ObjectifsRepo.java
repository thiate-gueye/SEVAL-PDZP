package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Objectifs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ObjectifsRepo extends JpaRepository<Objectifs,Long> {
    Objectifs findByCode(String code);
}
