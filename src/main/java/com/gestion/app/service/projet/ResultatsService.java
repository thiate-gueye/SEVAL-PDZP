package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.Resultats;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.projet.IndicateursRepo;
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
    @Autowired private IndicateursRepo indicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Resultats> resultats() {
        return resultatsRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_resultat(Resultats resultat)  {
        Indicateurs indicateur = indicateursRepo.findByCode(resultat.getCodeInd());
        if (indicateur == null) {
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + resultat.getCodeInd());
        }
        resultat.setIndicateur(indicateur);
        resultatsRepo.save(resultat);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_resultat(Long id, String codeInd, String source, String methode,  String frequence, String responsable){
        Resultats resultat = new Resultats();
        Indicateurs indicateur = indicateursRepo.findByCode(codeInd);
        if (indicateur == null) {
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + codeInd);
        }
        resultat.setId(id);
        resultat.setIndicateur(indicateur);
        resultat.setMethode(methode);
        resultat.setFrequence(frequence);
        resultat.setSource(source);
        resultat.setResponsable(responsable);
        resultatsRepo.save(resultat);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_resultat(Long id) {
        resultatsRepo.deleteById(id);
        entityManager.flush();
    }
}
