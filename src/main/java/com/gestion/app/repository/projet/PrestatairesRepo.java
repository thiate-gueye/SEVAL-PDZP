package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Acquisitions;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.TypePrestataires;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrestatairesRepo extends JpaRepository<Prestataires, Long> {
    Prestataires findByReference(String reference);
    List<Prestataires> findByAcquisitions(Acquisitions acquisitions);
}
