package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.PSE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PSERepo extends JpaRepository<PSE,Long> {
}
