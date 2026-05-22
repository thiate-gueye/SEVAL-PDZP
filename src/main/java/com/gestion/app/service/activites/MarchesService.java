package com.gestion.app.service.activites;

import com.gestion.app.model.activites.*;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.repository.activites.TachesRepo;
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
    @Autowired private TachesRepo tachesRepo;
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

    public List<Marches> marchesByTypeConst(){
        return marchesRepo.findAllByTypeMarcheConst(TypeMarches.CONSULTANCES);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_marche(Marches marche){
        Taches tache = tachesRepo.getReferenceById(marche.getCodeTache());
        marche.setTache(tache);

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
    public void update_marche(Long id, String code, Long codeBAD,String codeZone, Long codeTache,
                              LocalDate ordreService, LocalDate cloture, double montant, String codePresta,
                              int delaisExecution, StatutMarches statut, String commentaire) {

        Marches marche =marchesRepo.getReferenceById(id);

        if(!codePresta.equals("-1")){
            Prestataires prestataire = prestatairesRepo.findByReference(codePresta);
            if(prestataire == null)
                throw new EntityNotFoundException("Aucun prestataire trouvé avec la reference : " + codePresta);
            marche.setPrestataire(prestataire);
        }

        Taches tache = tachesRepo.getReferenceById(codeTache);
        marche.setTache(tache);

        if(!codeZone.equals("-1") && !codeZone.equals("")){
            ZonesInterventions zone = zonesRepo.findByCommune(codeZone);
            if(zone == null)
                throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + codeZone);
            marche.setZone(zone);
        }else {
            marche.setZone(null);
        }

        marche.setCode(code);
        marche.setCodeBAD(codeBAD);
        marche.setMontant(montant);
        if(ordreService != null){
            if(ordreService.isAfter(LocalDate.now()))
                throw new EntityNotFoundException("La date d'ordre de service ne peut pas être postérieure à la date du jour");
            marche.setOrdreService(ordreService);
        }
        marche.setClocture(cloture);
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
