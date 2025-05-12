package com.gestion.app.repository;

import com.gestion.app.model.Decaissement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DecaissementRepository extends JpaRepository<Decaissement, Long> {
    List<Decaissement> findByActiviteId(Long activiteId);
    List<Decaissement> findByMarcheTravauxId(Long marcheTravauxId);
    List<Decaissement> findByMarcheFournituresId(Long marcheFournituresId);
    List<Decaissement> findByMarcheConsultanceId(Long marcheConsultanceId);
}