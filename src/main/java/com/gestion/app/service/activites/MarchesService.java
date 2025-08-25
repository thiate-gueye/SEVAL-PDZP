package com.gestion.app.service.activites;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.projet.PrestatairesRepo;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MarchesService {
    @Autowired private MarchesRepo marchesRepo;
    @Autowired private ActivitesRepo activitesRepo;
    @Autowired private ZonesInterventionsRepo zonesRepo;
    @Autowired private PrestatairesRepo prestatairesRepo;
    @PersistenceContext  private EntityManager entityManager;

    public List<Marches> marches(){
        return marchesRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    public List<Marches> marchesByType(TypeMarches type){
        return marchesRepo.findAllByTypeMarche(type);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_marche(Marches marche){
        Activites activite = activitesRepo.findByCode(marche.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + marche.getCodeActivite());
        marche.setActivite(activite);

        if(!marche.getCodeZone().equals("-1")){
            ZonesInterventions zone = zonesRepo.findByCommune(marche.getCodeZone());
            if(zone == null)
                throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + marche.getCodeZone());
            marche.setZone(zone);
        }
        marchesRepo.save(marche);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_marche(Long id, String code, Long codeBAD, TypeMarches typeMarche, String codeZone,
                              String codeActivite, String designation, LocalDate ordreService, LocalDate cloture, double montant,
                              String codePresta, String sourceFinancement, int delaisExecution, StatutMarches statut, String commentaire) {

        Marches marche = new Marches();

        if(!codePresta.equals("-1")){
            Prestataires prestataire = prestatairesRepo.findByReference(codePresta);
            if(prestataire == null)
                throw new EntityNotFoundException("Aucun prestataire trouvé avec la reference : " + codePresta);
            marche.setPrestataire(prestataire);
        }

        Activites activite = activitesRepo.findByCode(codeActivite);
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + codeActivite);
        marche.setActivite(activite);

        if(!codeZone.equals("-1")){
            ZonesInterventions zone = zonesRepo.findByCommune(codeZone);
            if(zone == null)
                throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + codeZone);
            marche.setZone(zone);
        }

        marche.setId(id);
        marche.setCode(code);
        marche.setCodeBAD(codeBAD);
        marche.setTypeMarche(typeMarche);
        marche.setDesignation(designation);
        marche.setMontant(montant);
        marche.setOrdreService(ordreService);
        marche.setClocture(cloture);
        marche.setSourceFinancement(sourceFinancement);
        marche.setDelaisExecution(delaisExecution);
        marche.setCommentaire(commentaire);
        marche.setStatut(statut);
        marchesRepo.save(marche);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_marche(Long id) {
        marchesRepo.deleteById(id);
        entityManager.flush();
    }
}
