package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.TypePrestataires;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrestatairesRepo extends JpaRepository<Prestataires, Long> {
    Prestataires findByReference(String reference);

    List<Prestataires> findAllByType(TypePrestataires type);

    @Query("SELECT p FROM Prestataires p WHERE p.type IN(TypePrestataires.ENTREPRISE, TypePrestataires.ENTREPRISE_FOURNISSEUR)")
    List<Prestataires> findPrestatairesTravaux();

    @Query("SELECT p FROM Prestataires p WHERE p.type IN(TypePrestataires.FOURNISSEUR, TypePrestataires.ENTREPRISE_FOURNISSEUR)")
    List<Prestataires> findPrestatairesFournitures();
}
