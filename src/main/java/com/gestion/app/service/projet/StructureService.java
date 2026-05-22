package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Composantes;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.projet.ComposantesRepo;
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
public class StructureService {

    @Autowired private ComposantesRepo composantesRepo;
    @Autowired private SousComposantesRepo sousComposantesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Composantes> composantes() {
        return composantesRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    public List<SousComposantes> sous_composantes() {
        return sousComposantesRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long add_composante(Composantes composante) {
        Composantes c = composantesRepo.save(composante);
        entityManager.flush();
        return c.getId();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateComposante(Composantes composante) {
        if(composante.getSousComposantes() != null ){
            for (SousComposantes sc:composante.getSousComposantes()) {
                sc.setComposante(composante);
            }
            if(composante.sumBudgetSC() > composante.getBudget())
                throw new RuntimeException("Montant des sous composantes dépasse celle de la composante");
        }
        composantesRepo.save(composante);
        entityManager.flush();
    }
    public Composantes composante(Long id) {
        return  composantesRepo.findById(id).orElseThrow();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_composante(Long id) {
        composantesRepo.deleteById(id);
        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_sc(SousComposantes sc) {
        if(sc.getBudget() == null || sc.getLibelle() == null || sc.getCode() == null || sc.getLibelle().equals("") || sc.getCode().equals(""))
            throw new RuntimeException("Veuillez vérifier votre saisie : certaines valeurs sont incorrectes");
        sc.setComposante(composantesRepo.getReferenceById(sc.getIdComp()));
        if(sc.getComposante().sumBudgetSC()+sc.getBudget() > sc.getComposante().getBudget())
            throw new RuntimeException("Montant des sous composantes dépasse celle de la composante");
        sousComposantesRepo.save(sc);
        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long delete_sc(Long id) {
        Long idComp = sousComposantesRepo.getReferenceById(id).getComposante().getId();
        sousComposantesRepo.deleteById(id);
        return idComp;
    }
}
