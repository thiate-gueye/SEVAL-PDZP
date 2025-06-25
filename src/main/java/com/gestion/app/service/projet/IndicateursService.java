package com.gestion.app.service.projet;

import com.gestion.app.model.projet.CiblesIndicateurs;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.Resultats;
import com.gestion.app.repository.projet.CiblesIndicateursRepo;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.ResultatsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class IndicateursService {

    @Autowired private ResultatsRepo resultatsRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @Autowired private CiblesIndicateursRepo ciblesIndicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Indicateurs> indicateurs(){
        return indicateursRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_indicateur(Indicateurs indicateur, double c26, double c28, double c30){
        Resultats resultat = resultatsRepo.findByCode(indicateur.getCodeResult());
        if (resultat == null)
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + indicateur.getCodeResult());
        indicateur.setResultat(resultat);
        indicateur = indicateursRepo.save(indicateur);
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2026, c26));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2028, c28));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2030, c30));

        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_indicateur(long id, String code, String libelle, String codeResult, String description,
                                   String source, String frequence, double c26, double c28, double c30, String old) {

        Resultats resultat = resultatsRepo.findByCode(codeResult);
        if (resultat == null) {
            throw new EntityNotFoundException("Aucun résultat trouvé avec le code : " + codeResult);
        }

        Indicateurs indicateur = indicateursRepo.findByCode(old);
        if (indicateur == null) {
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + old);
        }

        CiblesIndicateurs ciblesIndicateur;
        if (indicateur.getCiblesIndicateurs().get(0).getValeur() != c26) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2026);
            ciblesIndicateur.setValeur(c26);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }
        if (indicateur.getCiblesIndicateurs().get(1).getValeur() != c28) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2028);
            ciblesIndicateur.setValeur(c28);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }
        if (indicateur.getCiblesIndicateurs().get(2).getValeur() != c30) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2030);
            ciblesIndicateur.setValeur(c30);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }

        indicateur.setResultat(resultat);
        indicateur.setFrequence_suivi(frequence);
        indicateur.setSource_verification(source);
        indicateur.setDescription(description);
        indicateur.setCode(code);
        indicateur.setLibelle(libelle);
        indicateursRepo.save(indicateur);

        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_indicateur(String code) {

        Indicateurs indicateur = indicateursRepo.findByCode(code);
        ciblesIndicateursRepo.delete(indicateur.getCiblesIndicateurs().get(0));
        ciblesIndicateursRepo.delete(indicateur.getCiblesIndicateurs().get(1));
        ciblesIndicateursRepo.delete(indicateur.getCiblesIndicateurs().get(2));
        indicateursRepo.delete(indicateur);

        entityManager.flush();
    }
}

