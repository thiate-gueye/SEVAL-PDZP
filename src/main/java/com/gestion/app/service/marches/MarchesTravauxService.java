package com.gestion.app.service.marches;

import com.gestion.app.dto.NiveauxExecDTO;
import com.gestion.app.dto.SuiviMarchesTravauxDTO;
import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.NiveauxExec;
import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.activites.SuiviPTBARepo;
import com.gestion.app.repository.planifications.PlanifMarchesTravauxRepo;
import com.gestion.app.repository.suivis.NiveauxExecRepo;
import com.gestion.app.repository.suivis.SuiviMarchesTravauxRepo;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class MarchesTravauxService {

    @Autowired private PlanifMarchesTravauxRepo planningRepo;
    @Autowired private SuiviMarchesTravauxRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
    @Autowired private NiveauxExecRepo niveauxExecRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifMarchesTravaux> planifMarchesTravaux(){
        return planningRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    private StatutMarches getStatutMarche(Long id){
        List<StatutPlanning> status = planningRepo.getAllStatut(id);
        if (status.isEmpty())
            return StatutMarches.NON_DU;
        else if(status.contains(StatutPlanning.EN_EXECUTION))
            return StatutMarches.EN_EXECUTION;
        if(status.contains(StatutPlanning.PLANIFIE))
            return StatutMarches.PLANIFIE;
        else if (status.contains(StatutPlanning.ACHEVEE))
            return StatutMarches.ACHEVE;
        else
            return StatutMarches.NON_DU;
    }

    private StatutPlanning getStatutPlanning(Long id){
        Double taux = niveauxExecRepo.getTaux(id);
        if(taux == null)
            return StatutPlanning.PLANIFIE;
        if (taux < 100)
            return StatutPlanning.EN_EXECUTION;
        else
            return  StatutPlanning.ACHEVEE;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesTravaux planning) {
        Marches marche = marchesRepo.findByCode(planning.getCodeMarche());
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + planning.getCodeMarche());
        if(marche.getZone() == null)
            throw new EntityNotFoundException("Commune porteuse du marché requise");
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new EntityNotFoundException("Responsable de cette sous-activité requis au niveau du PTBA");
        planning.setMarche(marche);
        planning.setNature(planning.getNature().toUpperCase());
        planning.setVillage(planning.getVillage().toUpperCase());
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());

        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_planning(Long id, String code, StatutPlanning statut, String codeMarche, String village, String nature, double quantite) {
        Marches marche = marchesRepo.findByCode(codeMarche);
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + codeMarche);
        if(marche.getZone() == null)
            throw new EntityNotFoundException("Commune porteuse du marché requise");
        PlanifMarchesTravaux planning = new PlanifMarchesTravaux();
        planning.setMarche(marche);
        planning.setId(id);
        planning.setCode(code);
        planning.setNature(nature.toUpperCase());
        planning.setVillage(village.toUpperCase());
        planning.setStatut(statut);
        planning.setQuantite(quantite);
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id){
        PlanifMarchesTravaux planning = planningRepo.getReferenceById(id);
        List<Long> listSuivi = suiviRepo.findAllByIdPlanning(id);
        for (Long i : listSuivi) {
            delete_suivi(i);
        }
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesTravaux> suiviMarchesTravaux(){
        return suiviRepo.findAll();
    }

    public List<Integer> getAllDates() {
        return suiviRepo.getAllDates();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_suivi(SuiviMarchesTravaux suivi) {
        PlanifMarchesTravaux planning = planningRepo.findByCode(suivi.getCodePlanning());
        if (planning == null) {
            throw new EntityNotFoundException("Aucun planning trouvé avec le code : " + suivi.getCodePlanning());
        }
        if(planning.getMarche().getMontant() <= 0)
            throw new EntityNotFoundException("Le montant du marché requise");
        if(planning.getMarche().getPrestataire() == null)
            throw new EntityNotFoundException("L'attributaire du marché requise");
        if(planning.getMarche().getDelaisExecution() <=0)
            throw new EntityNotFoundException("Le délai d'exécution du marché requise");
        if(planning.getMarche().getOrdreService() == null)
            throw new EntityNotFoundException("La date d'ordre de service du marché requise");

        suivi.setPlanning(planning);
        SuiviMarchesTravaux s = suiviRepo.save(suivi);
        NiveauxExec ne = new NiveauxExec();
        ne.setSuivi(s);
        niveauxExecRepo.save(ne);
        Long idSuivi = suiviPTBARepo.getIdSuiviByIdTache(planning.getMarche().getTache().getId());
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, idSuivi);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, String code, String codePlanning, double taux, String commentaire) {
        PlanifMarchesTravaux planning = planningRepo.findByCode(codePlanning);
        if (planning == null) {
            throw new EntityNotFoundException("Aucun planning trouvé avec le code : " + codePlanning);
        }
        LocalDate currentDate = LocalDate.now();
        SuiviMarchesTravaux suivi = new SuiviMarchesTravaux();
        suivi.setId(id);
        suivi.setPlanning(planning);
        suiviRepo.save(suivi);
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_suivi(Long id){
        SuiviMarchesTravaux suivi = suiviRepo.getReferenceById(id);
        Long idSuivi = suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId());
        niveauxExecRepo.deleteAll(niveauxExecRepo.findAllByIdSuivi(id));
        suiviRepo.deleteById(id);
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
        suiviPTBARepo.achevementSuivi(StatutPTBA.NON_DU, "", null, idSuivi);
        entityManager.flush();
    }

    public List<SuiviMarchesTravauxDTO> getSuivis() {
        return suiviRepo.findAll().stream()
                .map(SuiviMarchesTravauxDTO::new)
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateTaux(Long id, int annee, int mois, double taux, Long suivi) {
        if(taux > 100)
            return;
        NiveauxExec ne = new NiveauxExec();
        ne.setTaux(taux);
        ne.setAnnee(annee);
        ne.setMois(mois);
        ne.setId(id);
        SuiviMarchesTravaux se = suiviRepo.getReferenceById(suivi);
        ne.setSuivi(se);
        niveauxExecRepo.save(ne);
        Double tsuivi = niveauxExecRepo.getTaux(se.getId());
        suiviRepo.changeTaux(suivi, tsuivi);
        StatutPlanning sp = getStatutPlanning(se.getId());
        planningRepo.changeStatutPlanning(sp, se.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(se.getPlanning().getMarche().getId()), se.getPlanning().getMarche().getId());
        Long idSuivi = suiviPTBARepo.getIdSuiviByIdTache(se.getPlanning().getMarche().getTache().getId());
        if(tsuivi == 100)
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, "", LocalDate.now(), idSuivi);
        else if(tsuivi < 100 && tsuivi >= 0)
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, idSuivi);
        else
            suiviPTBARepo.achevementSuivi(StatutPTBA.NON_DU, "", null, idSuivi);
    }

    public List<PlanifMarchesTravaux> newPlanifMT() {
        return planningRepo.newPlanifMT();
    }

    public List<String> getAllRegions() {
        return suiviRepo.findAllRegions();
    }
}
