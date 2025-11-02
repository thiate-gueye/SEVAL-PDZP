package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.planifications.PlanifMarchesConsultancesRepo;
import com.gestion.app.repository.suivis.SuiviMarchesConsultancesRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
public class MarchesConsultancesService {

    @Autowired private PlanifMarchesConsultancesRepo planningRepo;
    @Autowired private SuiviMarchesConsultancesRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifMarchesConsultances> planifMarchesConsultances(){
        return planningRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    private StatutMarches getStatutMarche(Long id){
        List<StatutPlanning> status = planningRepo.getAllStatut(id);
        if (status.isEmpty())
            return StatutMarches.NON_DU;
        if(status.contains(StatutPlanning.PLANIFIE))
            return StatutMarches.PLANIFIE;
        else if(status.contains(StatutPlanning.EN_EXECUTION))
            return StatutMarches.EN_EXECUTION;
        else if (status.contains(StatutPlanning.ACHEVEE))
            return StatutMarches.ACHEVE;
        else if (status.contains(StatutPlanning.ANNULEE))
            return StatutMarches.EN_RESILIATION;
        else
            return StatutMarches.NON_DU;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesConsultances marcheConsultance) {
        Marches marche = marchesRepo.findByCode(marcheConsultance.getCodeMarche());
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + marcheConsultance.getMarche());
        marcheConsultance.setMarche(marche);
        planningRepo.save(marcheConsultance);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_planning(Long id, String code, StatutPlanning statut, String codeMarche, LocalDate dpd, LocalDate dnm, LocalDate drp, LocalDate drd) {
        Marches marche = marchesRepo.findByCode(codeMarche);
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + codeMarche);
        PlanifMarchesConsultances planning = new PlanifMarchesConsultances();
        planning.setId(id);
        planning.setCode(code);
        planning.setMarche(marche);
        planning.setDpd(dpd);
        planning.setDnm(dnm);
        planning.setDrp(drp);
        planning.setDrd(drd);
        planning.setStatut(statut);
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id){
        PlanifMarchesConsultances planning = planningRepo.getReferenceById(id);
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesConsultances> suiviMarchesConsultances() {
        return suiviRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_suivi(SuiviMarchesConsultances suivi) {
        PlanifMarchesConsultances planning = planningRepo.findByCode(suivi.getCodePlanning());
        if(planning == null)
            throw new EntityNotFoundException("Aucun planning trouvé avec le code : " + suivi.getCodePlanning());
        suivi.setPlanning(planning);

        if(suivi.getDrd() != null) {
            suivi.setTauxExecution(100);
            planningRepo.changeStatutPlanning(StatutPlanning.ACHEVEE, suivi.getPlanning().getId());
        }
        else if(suivi.getDrp() != null) {
            suivi.setTauxExecution(70);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
        }
        else if(suivi.getDnm() != null) {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            suivi.setTauxExecution(20);
        }
        else {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            suivi.setTauxExecution(0);
        }

        LocalDate currentDate = LocalDate.now();
        String code = "S_"+suivi.getCodePlanning()+"_"+currentDate.getMonthValue()+"_"+currentDate.getYear();
        suivi.setCode(code);
        suivi.setDateSuivi(currentDate);
        suivi.setAnnee(currentDate.getYear());
        suivi.setMois(currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase());
        suiviRepo.save(suivi);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, String codePlanning, LocalDate dd, LocalDate dnm, LocalDate drp, LocalDate drd, String commentaire) {
        SuiviMarchesConsultances suivi = suiviRepo.getReferenceById(id);
        PlanifMarchesConsultances planning = planningRepo.findByCode(codePlanning);
        if(planning == null)
            throw new EntityNotFoundException("Aucun planning trouvé avec le code : " + codePlanning);
        suivi.setPlanning(planning);
        suivi.setDd(dd);
        suivi.setDnm(dnm);
        suivi.setDrp(drp);
        suivi.setDrd(drd);
        suivi.setCommentaire(commentaire);

        if(suivi.getDrd() != null) {
            suivi.setTauxExecution(100);
            planningRepo.changeStatutPlanning(StatutPlanning.ACHEVEE, suivi.getPlanning().getId());
        }
        else if(suivi.getDrp() != null) {
            suivi.setTauxExecution(70);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
        }
        else if(suivi.getDnm() != null) {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            suivi.setTauxExecution(20);
        }
        else {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            suivi.setTauxExecution(0);
        }
        suiviRepo.save(suivi);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_suivi(Long id){
        SuiviMarchesConsultances suivi = suiviRepo.getReferenceById(id);
        suiviRepo.deleteById(id);
        entityManager.flush();
    }
}
