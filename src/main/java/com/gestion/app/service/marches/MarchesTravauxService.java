package com.gestion.app.service.marches;

import com.gestion.app.dto.NiveauxExecDTO;
import com.gestion.app.dto.SuiviMarchesTravauxDTO;
import com.gestion.app.exception.BusinessException;
import com.gestion.app.dto.SuiviTravauxDTO;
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
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.service.projet.SuiviIndicateursAutoService;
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
import java.util.List;
import java.util.Optional;

@Service
public class MarchesTravauxService {

    @Autowired private PlanifMarchesTravauxRepo planningRepo;
    @Autowired private SuiviMarchesTravauxRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @Autowired private NiveauxExecRepo niveauxExecRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
    @Autowired private SuiviIndicateursAutoService suiviIndicateursAutoService;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifMarchesTravaux> planifMarchesTravaux(){
        return planningRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    public List<PlanifMarchesTravaux> associationsTravaux(){
        return planningRepo.findAssociationsTravaux();
    }

    private StatutMarches getStatutMarche(Long id){
        List<StatutPlanning> status = planningRepo.getAllStatut(id);
        if (status.isEmpty())
            return StatutMarches.NON_DU;
        else if(status.contains(StatutPlanning.EN_COURS))
            return StatutMarches.EN_EXECUTION;
        if(status.contains(StatutPlanning.PLANIFIE))
            return StatutMarches.PLANIFIE;
        else if (status.contains(StatutPlanning.TERMINEE))
            return StatutMarches.ACHEVE;
        else
            return StatutMarches.NON_DU;
    }

    private StatutPlanning getStatutPlanning(Long id){
        Double taux = niveauxExecRepo.getTaux(id);
        if(taux == null)
            return StatutPlanning.PLANIFIE;
        if (taux < 100)
            return StatutPlanning.EN_COURS;
        else
            return  StatutPlanning.TERMINEE;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesTravaux planning, boolean add) {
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
        planning.setIndicateur(indicateursRepo.getReferenceById(planning.getIdInd()));
        if(add){
            planningRepo.save(planning);
        }else{
            if(planning.getStatut().equals(StatutPlanning.EN_COURS)){
                planning.setAssociation(planningRepo.findAssociationByPlanningId(planning.getId()));
                if(marche.getMontant() <= 0 || marche.getPrestataire() == null|| marche.getDelaisExecution() <=0||
                        marche.getOrdreService() == null)
                    throw new EntityNotFoundException("Veuillez compléter les informations obligatoires du marché");
                PlanifMarchesTravaux pmt = planningRepo.save(planning);
                SuiviMarchesTravaux smt = new SuiviMarchesTravaux();
                smt.setPlanning(pmt);
                NiveauxExec ne = new NiveauxExec();
                ne.setSuivi(smt);
                niveauxExecRepo.save(ne);
            }else
                planningRepo.save(planning);
        }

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
    public void add_suivi(Long id) {
        SuiviMarchesTravaux suivi = suiviRepo.getReferenceById(id);
        PlanifMarchesTravaux planning = planningRepo.getReferenceById(suivi.getPlanning().getId());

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
    public void updateTaux(Long suivi, int annee, int mois, double taux) {
        if(taux > 100)
            return;
        SuiviMarchesTravaux seRef = suiviRepo.getReferenceById(suivi);
        Marches marcheRef = seRef.getPlanning().getMarche();
        if(marcheRef.getOrdreService() != null){
            LocalDate os = marcheRef.getOrdreService();
            if(annee < os.getYear() || (annee == os.getYear() && mois < os.getMonthValue()))
                throw new BusinessException("Saisie impossible : le mois est antérieur à la date d'ordre de service ("
                        + os + ").");
        }
        LocalDate now = LocalDate.now();
        if(annee > now.getYear() || (annee == now.getYear() && mois > now.getMonthValue()))
            throw new BusinessException("Saisie impossible : le mois est postérieur au mois en cours.");
        Optional<NiveauxExec> niveauxExec =niveauxExecRepo.findBySuiviIdAndAnneeAndMois(suivi, annee, mois);
        SuiviMarchesTravaux se = suiviRepo.getReferenceById(suivi);

        // valeur remise à zéro : la ligne de suivi du mois est supprimée
        if(taux == 0){
            niveauxExec.ifPresent(niveauxExecRepo::delete);
            Double reste = niveauxExecRepo.getTaux(suivi);
            double nouveauTaux = reste == null ? 0.0 : reste;
            if(nouveauTaux < se.getTauxExecution())
                suiviRepo.changeTaux(suivi, nouveauTaux);
            Long idSuiviZero = suiviPTBARepo.getIdSuiviByIdTache(se.getPlanning().getMarche().getTache().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, idSuiviZero);
            return;
        }

        boolean cloture = taux == 100 && se.getTauxExecution() < 100;
        NiveauxExec ne = niveauxExec.orElseGet(NiveauxExec::new);
        ne.setTaux(taux);
        ne.setAnnee(annee);
        ne.setMois(mois);
        ne.setSuivi(se);
        niveauxExecRepo.save(ne);
        if(se.getTauxExecution() <taux)
            suiviRepo.changeTaux(suivi, taux);

        Long idSuivi = suiviPTBARepo.getIdSuiviByIdTache(se.getPlanning().getMarche().getTache().getId());
        if(taux == 100)
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, "", LocalDate.now(), idSuivi);
        else if(taux < 100 && taux >= 0)
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, idSuivi);
        else
            suiviPTBARepo.achevementSuivi(StatutPTBA.NON_DU, "", null, idSuivi);

        if(cloture){
            PlanifMarchesTravaux planning = planningRepo.findById(se.getPlanning().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Planning introuvable"));
            if(planning.getIndicateur() != null){
                suiviIndicateursAutoService.alimenter(planning.getIndicateur().getId(), annee, mois,
                        (int) planning.getQuantite());
            }
        }
    }

    public List<PlanifMarchesTravaux> newPlanifMT() {
        return planningRepo.newPlanifMT();
    }

    public List<String> getAllRegions() {
        return suiviRepo.findAllRegions();
    }

    public List<SuiviTravauxDTO> getSuiviTravaux() {
        List<SuiviMarchesTravaux> suivis = suiviRepo.findAll();
        return suivis.stream()
                .map(this::toDTO)
                .toList();
    }

    private SuiviTravauxDTO toDTO(SuiviMarchesTravaux suivi) {
        PlanifMarchesTravaux planning = suivi.getPlanning();
        SuiviTravauxDTO dto = new SuiviTravauxDTO();
        dto.setId(suivi.getId());
        dto.setPlanningId(planning.getId());
        dto.setOrdreService(planning.getMarche().getOrdreService());
        dto.setCode(planning.getCode());
        dto.setTitre(planning.getMarche().getTache().getPtba().getDescription());
        dto.setPrestataire(planning.getMarche().getPrestataire().getPrestataire());
        dto.setCommune(planning.getMarche().getZone().getCommune());
        dto.setVillage(planning.getVillage());
        dto.setNombre(planning.getQuantite());
        dto.setInfrastructure(planning.getNature());
        switch (planning.getStatut()){
            case TERMINEE -> dto.setStatut("Terminé");
            case PLANIFIE -> dto.setStatut("Planifié");
            case EN_COURS -> dto.setStatut("En cours");
        }

        dto.setTauxExecution(suivi.getTauxExecution());
        List<NiveauxExecDTO> niveaux = suivi.getNiveauxExecs()
                .stream()
                .map(this::toNiveauDTO)
                .toList();
        dto.setNiveaux(niveaux);

        return dto;
    }

    private NiveauxExecDTO toNiveauDTO(NiveauxExec niveau) {
        NiveauxExecDTO dto = new NiveauxExecDTO();
        dto.setAnnee(niveau.getAnnee());
        dto.setMois(niveau.getMois());
        dto.setTaux(niveau.getTaux());
        return dto;
    }
}
