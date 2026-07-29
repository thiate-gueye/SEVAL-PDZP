package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Secteurs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecteursRepo extends JpaRepository<Secteurs, Long> {
}
