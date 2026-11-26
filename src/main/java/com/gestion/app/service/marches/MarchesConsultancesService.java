package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.StatutCalculator;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.activites.SuiviPTBARepo;
import com.gestion.app.repository.planifications.PlanifMarchesConsultancesRepo;
import com.gestion.app.repository.projet.IndicateursRepo;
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
import java.util.ArrayList;
import java.util.List;

@Service
public class MarchesConsultancesService {

    @Autowired private PlanifMarchesConsultancesRepo planningRepo;
    @Autowired private SuiviMarchesConsultancesRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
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
        else if(status.contains(StatutPlanning.EN_COURS))
            return StatutMarches.EN_EXECUTION;
        else if (status.contains(StatutPlanning.TERMINEE))
            return StatutMarches.ACHEVE;
        else
            return StatutMarches.NON_DU;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesConsultances planning, boolean add) {
        Marches marche = marchesRepo.findByCode(planning.getCodeMarche());
        if(marche == null)
            throw new RuntimeException("Aucun marché trouvé avec le code : " + planning.getMarche());
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new RuntimeException("Responsable de cette sous-activité requis au niveau du PTBA");
        if(planning.getDnm() != null && planning.getDpd().isAfter(planning.getDnm()))
            throw new RuntimeException("La date de démarrage doit précéder la réception du ROM");
        if(planning.getDrp() != null && planning.getDnm() != null && planning.getDnm().isAfter(planning.getDrp()))
            throw new RuntimeException("La réception du ROM doit précéder celle du rapport provisoire");
        if(planning.getDrp() != null && planning.getDrd() != null && planning.getDrp().isAfter(planning.getDrd()))
            throw new RuntimeException("La réception du  rapport provisoire doit précéder celle du rapport définitif");

        planning.setMarche(marche);
        planning.setIndicateur(indicateursRepo.getReferenceById(planning.getIdInd()));

        if(add) {
            planningRepo.save(planning);
        }else{
            if(planning.getStatut().equals(StatutPlanning.EN_COURS)){
                if(marche.getMontant() <= 0 || marche.getPrestataire() == null|| marche.getDelaisExecution() <=0||
                        marche.getOrdreService() == null)
                    throw new EntityNotFoundException("Veuillez compléter les informations obligatoires du marché");
                PlanifMarchesConsultances p = planningRepo.save(planning);
                List<SuiviMarchesConsultances> suiviList = new ArrayList<>();
                suiviList.add(createSuivi("01", p, "Démarrage", planning.getDpd()));
                suiviList.add(createSuivi("02", p, "Note méthodologique", planning.getDnm()));
                suiviList.add(createSuivi("03", p, "Rapport provisoire", planning.getDrp()));
                suiviList.add(createSuivi("04", p, "Rapport définitif", planning.getDrd()));
                suiviRepo.saveAll(suiviList);
            }else
                planningRepo.save(planning);
        }
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    private SuiviMarchesConsultances createSuivi(String code, PlanifMarchesConsultances p, String etape, LocalDate echeance) {
        SuiviMarchesConsultances suivi = new SuiviMarchesConsultances();
        suivi.setCode(p.getCode()+'.'+code);
        suivi.setPlanning(p);
        suivi.setEtape(etape);
        suivi.setStatut(StatutCalculator.calculerStatut(echeance));
        return suivi;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id){
        PlanifMarchesConsultances planning = planningRepo.getReferenceById(id);
        suiviRepo.deleteAll(suiviRepo.findAllByPlanningId(id));
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesConsultances> suiviMarchesRealises() {
        return suiviRepo.findMarchesRealises();
    }

    public List<SuiviMarchesConsultances> suiviMarchesEnCours() {
        List<SuiviMarchesConsultances> suivis = suiviRepo.findMarchesEnCours();
        for(SuiviMarchesConsultances suivi : suivis)
            suivi.setStatut(StatutCalculator.calculerStatut(suivi.getDatePrevue(suivi.getEtape())));
        return suivis;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, LocalDate dateReelle, String etape, String commentaire) {
        SuiviMarchesConsultances suivi = suiviRepo.getReferenceById(id);

        if(etape.equals("Démarrage")){
            if(dateReelle.isAfter(LocalDate.now()))
                throw new RuntimeException("La date de démarrage doit précéder la date du jour");
            if(dateReelle.isBefore(suivi.getPlanning().getMarche().getOrdreService()))
                throw new RuntimeException("La date de démarrage doit succéder la date d'ordre de service du marché");
            LocalDate dnm = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Note méthodologique");
            if(dnm != null && dateReelle.isAfter(dnm))
                throw new RuntimeException("La date de démarrage doit précéder la réception du ROM");
            suivi.setDateReelle(dateReelle);
            suivi.setCommentaire(commentaire);
            suiviRepo.save(suivi);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_COURS, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        if(etape.equals("Note méthodologique")){
            LocalDate dd = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Démarrage");
            LocalDate drp = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Rapport provisoire");
            if(dd == null)
                throw new RuntimeException("La date de démarrage requise");
            if(dateReelle.isAfter(LocalDate.now()))
                throw new RuntimeException("La réception du ROM doit précéder la date du jour");
            if(dd.isAfter(dateReelle))
                throw new RuntimeException("La date de démarrage doit précéder la réception du ROM");
            if(drp != null && dateReelle.isAfter(drp))
                throw new RuntimeException("La réception du ROM doit précéder celle du rapport provisoire");

            suivi.setDateReelle(dateReelle);
            suivi.setCommentaire(commentaire);
            suiviRepo.save(suivi);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_COURS, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        if(etape.equals("Rapport provisoire")){
            LocalDate dnm = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Note méthodologique");
            LocalDate drd = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Rapport définitif");

            if(dnm == null)
                throw new RuntimeException("La date de réception du ROM requise");
            if(dateReelle.isAfter(LocalDate.now()))
                throw new RuntimeException("La réception du rapport provisoire doit précéder la date du jour");
            if(dnm.isAfter(dateReelle))
                throw new RuntimeException("La réception du ROM doit précéder celle du rapport provisoire");
            if(drd != null && dateReelle.isAfter(drd))
                throw new RuntimeException("La réception du rapport provisoire doit précéder celle du rapport définitif");

            suivi.setDateReelle(dateReelle);
            suivi.setCommentaire(commentaire);
            suiviRepo.save(suivi);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_COURS, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        if(etape.equals("Rapport définitif")){
            LocalDate drp = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Rapport provisoire");

            if(drp == null)
                throw new RuntimeException("La date de réception du rapport provisoire requise");
            if(dateReelle.isAfter(LocalDate.now()))
                throw new RuntimeException("La réception du rapport définitif  doit précéder la date du jour");
            if(drp.isAfter(dateReelle))
                throw new RuntimeException("La réception du rapport provisoire doit précéder celle du rapport définitif");

            suivi.setDateReelle(dateReelle);
            suivi.setCommentaire(commentaire);
            suiviRepo.save(suivi);
           planningRepo.changeStatutPlanning(StatutPlanning.TERMINEE, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, dateReelle, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        entityManager.flush();
    }
}