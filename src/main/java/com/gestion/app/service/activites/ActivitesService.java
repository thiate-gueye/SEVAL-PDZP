package com.gestion.app.service.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.projet.Composantes;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.projet.ComposantesRepo;
import com.gestion.app.repository.projet.SousComposantesRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivitesService {
    @Autowired private ActivitesRepo activitesRepo;
    @Autowired private ComposantesRepo composantesRepo;
    @Autowired private SousComposantesRepo sousComposantesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Activites> activites(){
        return activitesRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_activite(Activites activite){
        Composantes composante = composantesRepo.findByCode(activite.getCodeComp());
        if(composante == null)
            throw new EntityNotFoundException("Aucune composante trouvée avec le code : " + activite.getCodeComp());
        activite.setComposante(composante);

        if(activite.getCodeSC() != null && !activite.getCodeSC().equals("")){
            SousComposantes sousComposante = sousComposantesRepo.findByCode(activite.getCodeSC());
            if(sousComposante == null)
                throw new EntityNotFoundException("Aucune sous composante trouvée avec le code : " + activite.getCodeSC());
            activite.setSousComposante(sousComposante);
        }

        activitesRepo.save(activite);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_activite(Long id, String code, String sous_composante, String codeComp, String libelle){
        Activites activite = new Activites();
        Composantes composante = composantesRepo.findByCode(codeComp);
        if(composante == null)
            throw new EntityNotFoundException("Aucune composante trouvée avec le code : " + codeComp);
        activite.setComposante(composante);

        if(sous_composante != null && !sous_composante.equals("")){
            SousComposantes sousComposante = sousComposantesRepo.findByCode(sous_composante);
            if(sousComposante == null)
                throw new EntityNotFoundException("Aucune sous-composante trouvée avec le code : " + sous_composante);
            activite.setSousComposante(sousComposante);
        }

        activite.setId(id);
        activite.setCode(code);
        activite.setLibelle(libelle);
        activitesRepo.save(activite);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_activite(Long id) {
        activitesRepo.deleteById(id);
        entityManager.flush();
    }
}
