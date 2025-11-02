package com.gestion.app.service.projet;

import com.gestion.app.model.projet.CiblesIndicateurs;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.Resultats;
import com.gestion.app.model.projet.Results;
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
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_indicateur(Indicateurs indicateur, double c26, double c27, double c28, double c29, double c30){
        indicateur = indicateursRepo.save(indicateur);
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2026, c26));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2027, c27));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2028, c28));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2029, c29));
        ciblesIndicateursRepo.save(new CiblesIndicateurs(indicateur, 2030, c30));

        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_indicateur(long id, String code, String libelle, Results resultat, String description,
                                  double c26, double c27, double c28, double c29, double c30, String old) {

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
        if (indicateur.getCiblesIndicateurs().get(1).getValeur() != c27) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2027);
            ciblesIndicateur.setValeur(c27);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }
        if (indicateur.getCiblesIndicateurs().get(2).getValeur() != c28) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2028);
            ciblesIndicateur.setValeur(c28);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }
        if (indicateur.getCiblesIndicateurs().get(3).getValeur() != c29) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2029);
            ciblesIndicateur.setValeur(c29);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }
        if (indicateur.getCiblesIndicateurs().get(4).getValeur() != c30) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByIndicateurAndAnnee(id, 2030);
            ciblesIndicateur.setValeur(c30);
            ciblesIndicateursRepo.save(ciblesIndicateur);
        }

        indicateur.setResultat(resultat);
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
        ciblesIndicateursRepo.delete(indicateur.getCiblesIndicateurs().get(3));
        ciblesIndicateursRepo.delete(indicateur.getCiblesIndicateurs().get(4));
        indicateursRepo.delete(indicateur);

        entityManager.flush();
    }
}

