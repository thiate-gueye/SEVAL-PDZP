package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.PTBA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PTBARepo extends JpaRepository<PTBA, Long> {
}
