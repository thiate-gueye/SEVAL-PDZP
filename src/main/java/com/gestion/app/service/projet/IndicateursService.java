package com.gestion.app.service.projet;

import com.gestion.app.model.projet.CategoriesInd;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.SuivisIndicateurs;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.SuivisIndicateursRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class IndicateursService {
    @Autowired private IndicateursRepo indicateursRepo;
    @Autowired private SuivisIndicateursRepo suivisIndicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Indicateurs> indicateurs() {
        return indicateursRepo.findAll(
                Sort.by(Sort.Direction.ASC, "code")
        );
    }

    public List<Indicateurs> indicateursFormationsAteliers() {
        List<Indicateurs> listes;
        listes = indicateursRepo.findAllByCategorie(CategoriesInd.FORMATIONS);
        listes.addAll(indicateursRepo.findAllByCategorie(CategoriesInd.ATELIERS));
        return listes;
    }

    public List<Indicateurs> indicateurs(CategoriesInd categorie) {
        return indicateursRepo.findAllByCategorie(categorie);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_indicateurs(Indicateurs Indicateurs)  {
        indicateursRepo.save(Indicateurs);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_indicateurs(Long id) {
        indicateursRepo.deleteById(id);
        entityManager.flush();
    }

    public Optional<Indicateurs> findById(Long id) {
        return indicateursRepo.findById(id);
    }

    public Optional<SuivisIndicateurs> findByIndicateurIdAndAnneeAndMois(Long indicateurId, int annee, int mois) {
        return suivisIndicateursRepo.findByIndicateurIdAndAnneeAndMois(indicateurId, annee, mois);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSuivi(SuivisIndicateurs suivi) {
        suivisIndicateursRepo.save(suivi);
        entityManager.flush();
    }
}
