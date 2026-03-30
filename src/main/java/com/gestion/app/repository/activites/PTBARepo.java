package com.gestion.app.repository.activites;

import com.gestion.app.model.activites.PTBA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PTBARepo extends JpaRepository<PTBA, Long> {
    @Query("SELECT distinct p.annee FROM PTBA p ORDER BY annee DESC")
    List<Integer> getAllDates();

    List<PTBA> findAllByAnnee(int annee);
}
