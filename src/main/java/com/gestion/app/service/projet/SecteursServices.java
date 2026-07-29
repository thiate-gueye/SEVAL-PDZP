package com.gestion.app.service.projet;

import com.gestion.app.model.planifications.Associations;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.projet.Composantes;
import com.gestion.app.model.projet.Secteurs;
import com.gestion.app.repository.planifications.AssociationsRepo;
import com.gestion.app.repository.planifications.PlanifMarchesFournituresRepo;
import com.gestion.app.repository.planifications.PlanifMarchesTravauxRepo;
import com.gestion.app.repository.projet.SecteursRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SecteursServices {
    @Autowired private SecteursRepo secteursRepo;
    @Autowired private AssociationsRepo associationsRepo;
    @Autowired private PlanifMarchesTravauxRepo travauxRepo;
    @Autowired private PlanifMarchesFournituresRepo biensRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<Secteurs> secteurs() {
        return  secteursRepo.findAll();
    }

    public List<Associations> associations() {
        return  associationsRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_secteur(Secteurs secteur) {
        secteur.setSigle(secteur.getSigle().toUpperCase());
        secteur.setDesignation(secteur.getDesignation().toUpperCase());
        secteursRepo.save(secteur);
        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_secteur(Long id) {
        secteursRepo.deleteById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long add_association(Associations association, List<Long> ptravaux, List<Long> pbiens, boolean add) {
        if((ptravaux == null || ptravaux.isEmpty()) && (pbiens == null || pbiens.isEmpty()))
            throw new RuntimeException("Plannings travaux ou biens requise");
        Secteurs secteur = secteursRepo.getReferenceById(association.getIdSecteur());
        if(!add) {
            travauxRepo.rasPlanningsByIdAssociation(association.getId());
            biensRepo.rasPlanningsByIdAssociation(association.getId());
        }
        if(ptravaux != null && !ptravaux.isEmpty()) {
            PlanifMarchesTravaux travaux;
            for (Long id : ptravaux) {
                travaux = travauxRepo.getReferenceById(id);
                travaux.setAssociation(association);
                association.getPlanifTravaux().add(travaux);
            }
        }
        if (pbiens != null && !pbiens.isEmpty()) {
            PlanifMarchesFournitures biens;
            for (Long id : pbiens) {
                biens = biensRepo.getReferenceById(id);
                biens.setAssociation(association);
                association.getPlanifFournitures().add(biens);
            }
        }
        association.setSecteur(secteur);

        associationsRepo.save(association);
        entityManager.flush();
        return association.getIdSecteur();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long delete_association(Long id) {
        Long selectedId = associationsRepo.getReferenceById(id).getSecteur().getId();
        associationsRepo.deleteById(id);
        entityManager.flush();
        return selectedId;
    }
}
