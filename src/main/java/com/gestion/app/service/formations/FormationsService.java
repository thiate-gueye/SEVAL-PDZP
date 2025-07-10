package com.gestion.app.service.formations;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.repository.activites.ActivitesRepo;
import com.gestion.app.repository.planifications.PlanifFormationsRepo;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class FormationsService {
    @Autowired private PlanifFormationsRepo planifFormationsRepo;
    @Autowired private ZonesInterventionsRepo zoneRepo;
    @Autowired private ActivitesRepo activitesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifFormations> planifFormations(){
        return planifFormationsRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_formation(PlanifFormations formation) {
        ZonesInterventions zone = zoneRepo.findByCommune(formation.getCodeZone());
        if(zone == null)
            throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + formation.getCodeZone());

        Activites activite = activitesRepo.findByCode(formation.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + formation.getCodeActivite());

        formation.setActivite(activite);
        formation.setZone(zone);
        formation.setStatut(StatutPlanning.PLANIFIE);
        planifFormationsRepo.save(formation);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_formation(Long id, String code, StatutPlanning statut, String thematique, String codeActivite, String codeZone, String financement, int nbreJour, int participants, double budget, LocalDate dateFormation) {
        ZonesInterventions zone = zoneRepo.findByCommune(codeZone);
        if(zone == null)
            throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + codeZone);

        Activites activite = activitesRepo.findByCode(codeActivite);
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + codeActivite);
        PlanifFormations formation = new PlanifFormations();
        formation.setId(id);
        formation.setCode(code);
        formation.setZone(zone);
        formation.setActivite(activite);
        formation.setDateFormation(dateFormation);
        formation.setBudget(budget);
        formation.setParticipants(participants);
        formation.setThematique(thematique);
        formation.setNbreJour(nbreJour);
        formation.setStatut(statut);
        formation.setSourceFinancement(financement);
        planifFormationsRepo.save(formation);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_activite(Long id) {
        planifFormationsRepo.deleteById(id);
        entityManager.flush();
    }

}
