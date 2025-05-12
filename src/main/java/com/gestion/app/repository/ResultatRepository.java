package com.gestion.app.repository;

import com.gestion.app.model.Resultat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultatRepository extends JpaRepository<Resultat, Long> {
    List<Resultat> findByActiviteId(Long activiteId);
    List<Resultat> findByMarcheTravauxId(Long marcheTravauxId);
    List<Resultat> findByMarcheFournituresId(Long marcheFournituresId);
    List<Resultat> findByMarcheConsultanceId(Long marcheConsultanceId);
}