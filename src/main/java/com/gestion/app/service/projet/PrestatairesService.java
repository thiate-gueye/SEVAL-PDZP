package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Acquisitions;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.TypePrestataires;
import com.gestion.app.repository.projet.PrestatairesRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrestatairesService {

    @Autowired private PrestatairesRepo prestatairesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Prestataires> prestataires(){
         return prestatairesRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }
    public List<Prestataires> prestatairesAcquisition(Acquisitions acquisition) {
        return prestatairesRepo.findByAcquisitions(acquisition);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_prestataire(Prestataires prestataire){
        prestatairesRepo.save(prestataire);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_prestataire(Prestataires prestataire){
        prestatairesRepo.save(prestataire);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_prestataire(Long id){
        prestatairesRepo.deleteById(id);
        entityManager.flush();
    }
}
