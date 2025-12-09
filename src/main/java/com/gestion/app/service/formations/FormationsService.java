package com.gestion.app.service.formations;

import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.model.suivis.SuiviFormations;
import com.gestion.app.repository.activites.TachesRepo;
import com.gestion.app.repository.planifications.PlanifFormationsRepo;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import com.gestion.app.repository.suivis.SuiviFormationsRepo;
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
    @Autowired private PlanifFormationsRepo planifRepo;
    @Autowired private SuiviFormationsRepo suiviRepo;
    @Autowired private ZonesInterventionsRepo zoneRepo;
    @Autowired private TachesRepo tachesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifFormations> planifFormations(){
        return planifRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_formation(PlanifFormations formation) {
        ZonesInterventions zone = zoneRepo.findByCommune(formation.getCodeZone());
        if(zone == null)
            throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + formation.getCodeZone());

        Taches tache = tachesRepo.getReferenceById(formation.getCodeTache());
        formation.setTache(tache);
        formation.setZone(zone);
        PlanifFormations pf = planifRepo.save(formation);

        SuiviFormations suivi = new SuiviFormations();
        suivi.setPlanning(pf);
        suiviRepo.save(suivi);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_formation(Long id, String code, StatutPlanning statut, String thematique, Long codeTache, String codeZone,
                                 String lieu, int nbreJour, int participants, LocalDate datePlanning) {
        ZonesInterventions zone = zoneRepo.findByCommune(codeZone);
        if(zone == null)
            throw new EntityNotFoundException("Aucune zone trouvée avec le nom : " + codeZone);
        Taches tache = tachesRepo.getReferenceById(codeTache);
        if(statut == StatutPlanning.EN_EXECUTION && tache.getBudget() <=0)
            throw new EntityNotFoundException("Le montant de la sous-activité correspondante requise pour poursuivre");
        PlanifFormations formation = new PlanifFormations();
        formation.setId(id);
        formation.setCode(code);
        formation.setZone(zone);
        formation.setLieu(lieu);
        formation.setTache(tache);
        formation.setParticipants(participants);
        formation.setThematique(thematique);
        formation.setNbreJour(nbreJour);
        formation.setDatePlanning(datePlanning);
        formation.setStatut(statut);
        planifRepo.save(formation);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_formation(Long id) {
        PlanifFormations planning = planifRepo.getReferenceById(id);
        suiviRepo.delete(suiviRepo.findByPlanning(planning));
        planifRepo.delete(planning);
        entityManager.flush();
    }

    public List<SuiviFormations> suiviFormation() {
        return suiviRepo.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void suivi_formation(Long id, String formateur, String lieu, int homme,
                                int femme, int jeune, LocalDate dateFormation, String commentaire) {
        SuiviFormations suivi = suiviRepo.getReferenceById(id);
        if(suivi.getPlanning().getTache().getBudget() <= 0)
            throw new EntityNotFoundException("Le montant de la sous-activité correspondante requise pour poursuivre");
        if(dateFormation.isAfter(LocalDate.now()))
            throw new EntityNotFoundException("La date de la formation doit précéder la date du jour");
        suivi.setDateFormation(dateFormation);
        suivi.setMembreHommes(homme);
        suivi.setMembreJeunes(jeune);
        suivi.setMembreFemmes(femme);
        suivi.setFormateur(formateur);
        suivi.setLieu(lieu);
        suivi.setCommentaire(commentaire);
        suivi.setTaux(100);
        suiviRepo.save(suivi);
        planifRepo.changeStatutPlanning(StatutPlanning.ACHEVEE, suivi.getPlanning().getId());
        entityManager.flush();
    }
}
