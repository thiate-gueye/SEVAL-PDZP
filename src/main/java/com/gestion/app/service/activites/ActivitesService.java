package com.gestion.app.service.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.ActivitesIndicateurs;
import com.gestion.app.model.activites.TypeActivites;
import com.gestion.app.model.projet.Composantes;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.IndicateursDTO;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.activites.ActivitesIndicateursRepo;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.projet.ComposantesRepo;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.SousComposantesRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivitesService {
    @Autowired private ActivitesRepo activitesRepo;
    @Autowired private ComposantesRepo composantesRepo;
    @Autowired private SousComposantesRepo sousComposantesRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @Autowired private ActivitesIndicateursRepo activitesIndicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Activites> activites(){
        List<Activites> activites = activitesRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        for (Activites act: activites) {
            act.setIndicateurs(activitesIndicateursRepo.findIndicateursByActiviteId(act.getId()));
        }
        return activites;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_activite(Activites activite, List<String> indicateurList){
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
        Indicateurs ind;
        ActivitesIndicateurs actInd;
        if (indicateurList != null && !indicateurList.isEmpty()){
            for (String indicateur: indicateurList) {
                ind = indicateursRepo.findByCode(indicateur);
                actInd = new ActivitesIndicateurs();
                actInd.setActivite(activite);
                actInd.setIndicateur(ind);
                activitesIndicateursRepo.save(actInd);
            }
        }
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_activite(Long id, String code, String sous_composante, String codeComp, String libelle,
    List<String> indicateurList){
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
        changeIndicateursActivites(activite, indicateurList);
        entityManager.flush();
    }

    private void changeIndicateursActivites(Activites activite, List<String> indicateurList){
        if(indicateurList != null && !indicateurList.isEmpty()){
            List<String> newInd = new ArrayList<>(indicateurList);
            List<String> oldInd = activitesIndicateursRepo.findIndicateursByActiviteId(activite.getId()).stream()
                    .map(IndicateursDTO::getCode)
                    .toList();
            List<String> toRemove = new ArrayList<>(oldInd);
            toRemove.removeAll(newInd);

            List<String> toAdd = new ArrayList<>(newInd);
            toAdd.removeAll(oldInd);

            ActivitesIndicateurs actInd;
            for (String ne: toAdd) {
                actInd = new ActivitesIndicateurs();
                actInd.setActivite(activite);
                actInd.setIndicateur(indicateursRepo.findByCode(ne));
                activitesIndicateursRepo.save(actInd);
            }

            for (String old: toRemove) {
                activitesIndicateursRepo.delete(activitesIndicateursRepo.findByActiviteAndIndicateur(activite, indicateursRepo.findByCode(old)));
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_activite(Long id) {
        activitesIndicateursRepo.deleteAllByActiviteId(id);
        activitesRepo.deleteById(id);
        entityManager.flush();
    }
}
