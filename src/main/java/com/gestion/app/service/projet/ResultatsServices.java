package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Resultats;
import com.gestion.app.repository.projet.ResultatsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResultatsServices {

    @Autowired private ResultatsRepo resultatsRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Resultats> resultats() {
        return resultatsRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_resultat(Resultats resultat){
        resultatsRepo.save(resultat);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_resultat(Long id){
        resultatsRepo.deleteById(id);
        entityManager.flush();
    }
}
