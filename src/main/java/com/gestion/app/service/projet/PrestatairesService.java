package com.gestion.app.service.projet;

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

    public List<Prestataires> prestatairesConsultances(TypePrestataires type){
        return prestatairesRepo.findAllByType(type);
    }

    public List<Prestataires> prestatairesTravaux(){
        return prestatairesRepo.findPrestatairesTravaux();
    }

    public List<Prestataires> prestatairesFournitures(){
        return prestatairesRepo.findPrestatairesFournitures();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_prestataire(Prestataires prestataire){
        prestatairesRepo.save(prestataire);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_prestataire(Long id, String reference, TypePrestataires type, String sigle, String prestataire, String contact, String email){
        Prestataires prestataires = new Prestataires();
        prestataires.setId(id);
        prestataires.setReference(reference);
        prestataires.setSigle(sigle);
        prestataires.setType(type);
        prestataires.setPrestataire(prestataire);
        prestataires.setContact(contact);
        prestataires.setEmail(email);
        prestatairesRepo.save(prestataires);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_prestataire(Long id){
        prestatairesRepo.deleteById(id);
        entityManager.flush();
    }
}
