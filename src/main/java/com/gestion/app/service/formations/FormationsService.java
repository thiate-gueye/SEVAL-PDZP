package com.gestion.app.service.formations;

import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.model.suivis.StatutCalculator;
import com.gestion.app.model.suivis.SuiviFormations;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.repository.activites.SuiviPTBARepo;
import com.gestion.app.repository.activites.TachesRepo;
import com.gestion.app.repository.planifications.PlanifFormationsRepo;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import com.gestion.app.repository.suivis.SuiviFormationsRepo;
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
public class FormationsService {
    @Autowired private PlanifFormationsRepo planifRepo;
    @Autowired private SuiviFormationsRepo suiviRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
    @Autowired private ZonesInterventionsRepo zoneRepo;
    @Autowired private IndicateursRepo indicateursRepo;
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
        int budgets = 0;
        if(planifRepo.getAllBudget(tache.getId()) != null)
            budgets = planifRepo.getAllBudget(tache.getId());
        if(budgets + formation.getBudget() > tache.getBudget())
            throw new EntityNotFoundException("Le budget de la sous-activité : "+tache.getCode()+" est insuffisant");
        formation.setTache(tache);
        formation.setZone(zone);
        formation.setLieu(formation.getLieu().toUpperCase());
        formation.setIndSession(indicateursRepo.getReferenceById(formation.getSession()));
        formation.setIndParticipant(indicateursRepo.getReferenceById(formation.getParticipant()));
        formation.setIndFemme(indicateursRepo.getReferenceById(formation.getFemme()));
        formation.setIndJeune(indicateursRepo.getReferenceById(formation.getJeune()));
        planifRepo.save(formation);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_formation(PlanifFormations formation,  int oldBudget) {
        if(formation.getCodeZone().equals("")){
            throw new EntityNotFoundException("Commune d'intervention requise");
        }
        ZonesInterventions zone = zoneRepo.findByCommune(formation.getCodeZone());
        if(zone == null)
            throw new EntityNotFoundException("Aucune commune trouvée avec le nom : " + formation.getCodeZone());

        Taches tache = tachesRepo.getReferenceById(formation.getCodeTache());
        int budgets = 0;
        if(planifRepo.getAllBudget(tache.getId()) != null)
            budgets = planifRepo.getAllBudget(tache.getId());
        if(budgets - oldBudget + formation.getBudget() > tache.getBudget())
            throw new EntityNotFoundException("Le budget de la sous-activité : "+tache.getCode()+" est insuffisant");
        formation.setTache(tache);
        formation.setZone(zone);
        formation.setLieu(formation.getLieu().toUpperCase());
        formation.setIndSession(indicateursRepo.getReferenceById(formation.getSession()));
        formation.setIndParticipant(indicateursRepo.getReferenceById(formation.getParticipant()));
        formation.setIndFemme(indicateursRepo.getReferenceById(formation.getFemme()));
        formation.setIndJeune(indicateursRepo.getReferenceById(formation.getJeune()));
        if(formation.getStatut().equals(StatutPlanning.EN_COURS)){
            SuiviFormations suivi = new SuiviFormations();
            PlanifFormations  plan = planifRepo.save(formation);
            suivi.setPlanning(plan);
            suiviRepo.save(suivi);
        }else
            planifRepo.save(formation);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_formation(Long id) {
        suiviRepo.deleteAll(suiviRepo.findAllByPlanningId(id));
        planifRepo.deleteById(id);
        entityManager.flush();
    }

    public List<SuiviFormations> suiviFormation() {
        List<SuiviFormations> suiviList = suiviRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
        for (SuiviFormations suivi : suiviList) {
            if(suivi.getDateFormation() == null && suivi.getPlanning().getDatePlanning() != null)
                suivi.setStatut(StatutCalculator.calculerStatut(suivi.getPlanning().getDatePlanning()));
        }
        return suiviList;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void suivi_formation(Long id, String formateur, String lieu, int homme, int femme, int jeune, LocalDate dateFormation,
                                String commentaire) {
        SuiviFormations suivi = suiviRepo.getReferenceById(id);
        if(suivi.getPlanning().getTache().getBudget() <= 0)
            throw new EntityNotFoundException("Le montant de la sous-activité correspondante requise");
        if(dateFormation.isAfter(LocalDate.now()))
            throw new EntityNotFoundException("La date de la formation doit précéder la date du jour");
        if(suivi.getPlanning().getZone() == null)
            throw new EntityNotFoundException("La commune d'intervention requise");
        suivi.setDateFormation(dateFormation);
        suivi.setMembreHommes(homme);
        suivi.setMembreJeunes(jeune);
        suivi.setMembreFemmes(femme);
        suivi.setFormateur(formateur);
        suivi.setLieu(lieu);
        suivi.setCommentaire(commentaire);
        suivi.setTaux(100);
        suiviRepo.save(suivi);
        planifRepo.changeStatutPlanning(StatutPlanning.TERMINEE, suivi.getPlanning().getId());
        List<StatutPlanning> allStatuts = planifRepo.getAllStatutPlanning(suivi.getPlanning().getTache().getId());
        if (allStatuts.isEmpty())
            suiviPTBARepo.achevementSuivi(StatutPTBA.NON_DU, "", null, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getTache().getId()));
        else if(allStatuts.contains(StatutPlanning.PLANIFIE))
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getTache().getId()));
        else if(allStatuts.contains(StatutPlanning.EN_COURS))
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getTache().getId()));
        else if(allStatuts.contains(StatutPlanning.TERMINEE))
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, dateFormation, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getTache().getId()));
        entityManager.flush();
    }
}
