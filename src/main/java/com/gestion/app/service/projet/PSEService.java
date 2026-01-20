package com.gestion.app.service.projet;

import com.gestion.app.model.projet.CRM;
import com.gestion.app.model.projet.CiblesIndicateurs;
import com.gestion.app.model.projet.PSE;
import com.gestion.app.model.projet.Results;
import com.gestion.app.repository.projet.CRMRepo;
import com.gestion.app.repository.projet.CiblesIndicateursRepo;
import com.gestion.app.repository.projet.PSERepo;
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
public class PSEService {
    @Autowired private PSERepo pseRepo;
    @Autowired private CRMRepo crmRepo;
    @Autowired private CiblesIndicateursRepo ciblesIndicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PSE> pses() {
        return pseRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_pse(PSE pse)  {
        pse = pseRepo.save(pse);
        CRM crm = new CRM();
        crm.setPse(pse);
        crm = crmRepo.save(crm);
        List<CiblesIndicateurs> list = new ArrayList<>();
        list.add(new CiblesIndicateurs(crm, 2026, 0));
        list.add(new CiblesIndicateurs(crm, 2027, 0));
        list.add(new CiblesIndicateurs(crm, 2028, 0));
        list.add(new CiblesIndicateurs(crm, 2029, 0));
        list.add(new CiblesIndicateurs(crm, 2030, 0));
        ciblesIndicateursRepo.saveAll(list);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_pse(Long id, String code, Results resultat, String indicateur, String description, int anneeRef,
                           double valeurRef, String source, String methode, String frequence, String responsable){
        PSE pse = new PSE();
        pse.setId(id);
        pse.setCode(code);
        pse.setResultat(resultat);
        pse.setIndicateur(indicateur);
        pse.setDescription(description);
        pse.setAnneeRef(anneeRef);
        pse.setValeurRef(valeurRef);
        pse.setMethode(methode);
        pse.setFrequence(frequence);
        pse.setSource(source);
        pse.setResponsable(responsable);
        pseRepo.save(pse);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_pse(Long id) {
        CRM crm = crmRepo.findByPse(pseRepo.getReferenceById(id));
        ciblesIndicateursRepo.deleteAll(crm.getCiblesIndicateurs());
        crmRepo.delete(crm);
        pseRepo.deleteById(id);
        entityManager.flush();
    }
}
