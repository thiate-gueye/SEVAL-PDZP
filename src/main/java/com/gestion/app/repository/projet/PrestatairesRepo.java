package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Prestataires;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrestatairesRepo extends JpaRepository<Prestataires, Long> {
}
