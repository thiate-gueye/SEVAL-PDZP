package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Objectifs;
import com.gestion.app.model.projet.Resultats;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.projet.ObjectifsRepo;
import com.gestion.app.repository.projet.ResultatsRepo;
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
public class ResultatsService {
    @Autowired private ResultatsRepo resultatsRepo;
    @Autowired private ObjectifsRepo objectifsRepo;
    @Autowired private SousComposantesRepo sousComposantesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Resultats> resultats() {
        return resultatsRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_resultat(Resultats resultat)  {
        Objectifs objectif = objectifsRepo.findByCode(resultat.getCodeObj());
        SousComposantes sousComposante = sousComposantesRepo.findByCode(resultat.getCodeSC());
        if (objectif == null)
            throw new EntityNotFoundException("Aucun objectif trouvé avec le code : " + resultat.getCodeObj());
        if(sousComposante == null)
            throw new EntityNotFoundException("Aucune sous composante trouvée avec le code : " + resultat.getCodeSC());

        resultat.setObjectif(objectif);
        resultat.setSousComposante(sousComposante);
        resultatsRepo.save(resultat);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_resultat(Long id, String code, String sous_composante, String objectif, String niveau, String libelle){
        Resultats resultats = new Resultats();
        resultats.setId(id);
        resultats.setCode(code);
        Objectifs objectifs = objectifsRepo.findByCode(objectif);
        SousComposantes sousComposante = sousComposantesRepo.findByCode(sous_composante);
        if (objectifs == null)
            throw new EntityNotFoundException("Aucun objectif trouvé avec le code : " + objectif );
        if(sousComposante == null)
            throw new EntityNotFoundException("Aucune sous composante trouvée avec le code : " + sous_composante);

        resultats.setSousComposante(sousComposante);
        resultats.setObjectif(objectifs);
        resultats.setNiveau(niveau);
        resultats.setLibelle(libelle);
        resultatsRepo.save(resultats);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_resultat(Long id) {
        resultatsRepo.deleteById(id);
        entityManager.flush();
    }
}
