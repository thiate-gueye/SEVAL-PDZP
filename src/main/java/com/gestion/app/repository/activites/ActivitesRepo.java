package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.TypeActivites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivitesRepo extends JpaRepository<Activites, Long> {

    List<Activites> findActivitesByType(TypeActivites type);

    Activites findByCode(String code);
}
