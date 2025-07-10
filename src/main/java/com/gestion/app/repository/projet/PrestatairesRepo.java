package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Prestataires;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrestatairesRepo extends JpaRepository<Prestataires, Long> {
    Prestataires findByReference(String reference);

    List<Prestataires> findAllByType(String type);

    @Query("SELECT p FROM Prestataires p WHERE p.type IN('MAÎTRE D''ŒUVRE', 'MAÎTRE D''ŒUVRE/FOURNISSEUR')")
    List<Prestataires> findPrestatairesTravaux();

    @Query("SELECT p FROM Prestataires p WHERE p.type IN('FOURNISSEUR', 'MAÎTRE D''ŒUVRE/FOURNISSEUR')")
    List<Prestataires> findPrestatairesFournitures();
}
