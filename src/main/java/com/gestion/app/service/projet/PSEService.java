package com.gestion.app.service.projet;

import com.gestion.app.model.projet.PSE;
import com.gestion.app.model.projet.Results;
import com.gestion.app.repository.projet.PSERepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PSEService {
    @Autowired private PSERepo pseRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PSE> pses() {
        return pseRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_pse(PSE pse)  {
        pseRepo.save(pse);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_pse(Long id, String code, Results resultat, String indicateur, String description, int anneeRef,
                           double valeurRef, double objectifProjet, String source, String methode, String frequence, String responsable){
        PSE pse = pseRepo.getReferenceById(id);
        pse.setCode(code);
        pse.setResultat(resultat);
        pse.setIndicateur(indicateur);
        pse.setDescription(description);
        pse.setAnneeRef(anneeRef);
        pse.setValeurRef(valeurRef);
        pse.setObjectifProjet(objectifProjet);
        pse.setMethode(methode);
        pse.setFrequence(frequence);
        pse.setSource(source);
        pse.setResponsable(responsable);
        pseRepo.save(pse);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_pse(Long id) {
        pseRepo.deleteById(id);
        entityManager.flush();
    }
}
