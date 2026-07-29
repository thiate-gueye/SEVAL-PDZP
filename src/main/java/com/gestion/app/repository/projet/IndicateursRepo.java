package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.CategoriesInd;
import com.gestion.app.model.projet.Indicateurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IndicateursRepo extends JpaRepository<Indicateurs,Long> {
    List<Indicateurs> findAllByCategorie(CategoriesInd categorie);
}
