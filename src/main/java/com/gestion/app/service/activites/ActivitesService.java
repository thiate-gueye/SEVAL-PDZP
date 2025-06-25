package com.gestion.app.service.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.TypeActivites;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.projet.SousComposantesRepo;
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
public class ActivitesService {
    @Autowired
    private ActivitesRepo activitesRepo;
    @Autowired
    private SousComposantesRepo sousComposantesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Activites> activites(){
        return activitesRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_activite(Activites activite){
        SousComposantes sousComposante = sousComposantesRepo.findByCode(activite.getCodeSC());
        if(sousComposante == null)
            throw new EntityNotFoundException("Aucune sous composante trouvée avec le code : " + activite.getCodeSC());

        activite.setSousComposante(sousComposante);
        activitesRepo.save(activite);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_activite(Long id, String code, String sous_composante, TypeActivites type, String libelle){
        SousComposantes sousComposante = sousComposantesRepo.findByCode(sous_composante);
        if(sousComposante == null)
            throw new EntityNotFoundException("Aucune sous composante trouvée avec le code : " + sous_composante);

        Activites activite = new Activites();
        activite.setId(id);
        activite.setCode(code);
        activite.setSousComposante(sousComposante);
        activite.setType(type);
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
