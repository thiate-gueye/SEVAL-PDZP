package com.gestion.app.service.projet;

import com.gestion.app.model.projet.CRM;
import com.gestion.app.model.projet.CiblesIndicateurs;
import com.gestion.app.repository.projet.CRMRepo;
import com.gestion.app.repository.projet.CiblesIndicateursRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CRMService {

    @Autowired private CRMRepo crmRepo;
    @Autowired private CiblesIndicateursRepo ciblesIndicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<CRM> crms(){
        return crmRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_crm(long id, double c26, double c27, double c28, double c29, double c30) {
        CRM crm = crmRepo.getReferenceById(id);
        CiblesIndicateurs ciblesIndicateur;
        List<CiblesIndicateurs> list = new ArrayList<>();
        if (crm.getCiblesIndicateurs().get(0).getValeur() != c26) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByCrmAndAnnee(id, 2026);
            ciblesIndicateur.setValeur(c26);
            list.add(ciblesIndicateur);
        }
        if (crm.getCiblesIndicateurs().get(1).getValeur() != c27) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByCrmAndAnnee(id, 2027);
            ciblesIndicateur.setValeur(c27);
            list.add(ciblesIndicateur);
        }
        if (crm.getCiblesIndicateurs().get(2).getValeur() != c28) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByCrmAndAnnee(id, 2028);
            ciblesIndicateur.setValeur(c28);
            list.add(ciblesIndicateur);
        }
        if (crm.getCiblesIndicateurs().get(3).getValeur() != c29) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByCrmAndAnnee(id, 2029);
            ciblesIndicateur.setValeur(c29);
            list.add(ciblesIndicateur);
        }
        if (crm.getCiblesIndicateurs().get(4).getValeur() != c30) {
            ciblesIndicateur = ciblesIndicateursRepo.findCibleByCrmAndAnnee(id, 2030);
            ciblesIndicateur.setValeur(c30);
            list.add(ciblesIndicateur);
        }
        ciblesIndicateursRepo.saveAll(list);
        crmRepo.save(crm);
        entityManager.flush();
    }
}

