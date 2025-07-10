package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.ZonesInterventions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ZonesInterventionsRepo extends JpaRepository<ZonesInterventions, Long> {
    ZonesInterventions findByCommune(String commune);
}
