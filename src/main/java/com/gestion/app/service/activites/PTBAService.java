package com.gestion.app.service.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.Bailleurs;
import com.gestion.app.model.activites.PTBA;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.activites.PTBARepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PTBAService {
    @Autowired private PTBARepo ptbaRepo;
    @Autowired private ActivitesRepo activitesRepo;
    @PersistenceContext EntityManager entityManager;

    public List<PTBA> ptbaList(){
        return ptbaRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_ptba(PTBA ptba, List<Bailleurs> bailleurs) {
        Activites activite = activitesRepo.findByCode(ptba.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + ptba.getCodeActivite());
        ptba.setActivite(activite);
        ptba.setFinancements(bailleurs);
        ptbaRepo.save(ptba);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_ptba(Long id, String codeActivite, String description, int budget, String partiesAssocies, List<Bailleurs> bailleurs) {
        PTBA ptba = ptbaRepo.getReferenceById(id);

        Activites activite = activitesRepo.findByCode(codeActivite);
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + codeActivite);
        ptba.setActivite(activite);
        ptba.setMontant(budget);
        ptba.setDescription(description);
        ptba.setPartiesAssocies(partiesAssocies);
        ptba.setFinancements(bailleurs.stream().distinct().toList());
        ptbaRepo.save(ptba);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_ptba(Long id) {
        ptbaRepo.deleteById(id);
        entityManager.flush();
    }

}
