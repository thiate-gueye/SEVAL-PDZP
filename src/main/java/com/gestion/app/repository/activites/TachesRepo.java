package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.PTBA;
import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.activites.TypeActivites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TachesRepo extends JpaRepository<Taches, Long> {
    List<Taches> findAllByTypeAndSuivi(TypeActivites type, boolean suivi);
}
