package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.StatutCalculator;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.activites.SuiviPTBARepo;
import com.gestion.app.repository.planifications.PlanifMarchesFournituresRepo;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.suivis.SuiviMarchesFournituresRepo;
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
public class MarchesFournituresService {
    @Autowired private PlanifMarchesFournituresRepo planningRepo;
    @Autowired private SuiviMarchesFournituresRepo suiviRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
    @Autowired private MarchesRepo marchesRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifMarchesFournitures> planifMarchesFournitures(){
        return planningRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    public List<PlanifMarchesFournitures> associationsBiens(){
        return planningRepo.findAssociationsBiens();
    }

    private StatutMarches getStatutMarche(Long id){
        List<StatutPlanning> status = planningRepo.getAllStatut(id);
        if (status.isEmpty())
            return StatutMarches.NON_DU;
        if(status.contains(StatutPlanning.PLANIFIE) &&
                (status.contains(StatutPlanning.EN_COURS) || status.contains(StatutPlanning.TERMINEE)))
            return StatutMarches.EN_EXECUTION;
        else if(status.contains(StatutPlanning.EN_COURS))
            return StatutMarches.EN_EXECUTION;
        else if(status.contains(StatutPlanning.PLANIFIE))
            return StatutMarches.PLANIFIE;
        else if (status.contains(StatutPlanning.TERMINEE))
            return StatutMarches.ACHEVE;
        else
            return StatutMarches.NON_DU;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesFournitures planning, boolean add) {
        Marches marche = marchesRepo.findByCode(planning.getCodeMarche());
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + planning.getCodeMarche());
        if(marche.getZone() == null)
            throw new EntityNotFoundException("Commune porteuse du marché requise");
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new EntityNotFoundException("Responsable de cette sous-activité requis au niveau du PTBA");
        planning.setMarche(marche);
        planning.setNature(planning.getNature().toUpperCase());
        planning.setLieuLivraison(planning.getLieuLivraison().toUpperCase());
        planning.setIndicateur(indicateursRepo.getReferenceById(planning.getIdInd()));

        if(add){
            planningRepo.save(planning);
        }else{
            planning.setAssociation(planningRepo.findAssociationByPlanningId(planning.getId()));
            PlanifMarchesFournitures pmf = planningRepo.save(planning);
            if(planning.getStatut().equals(StatutPlanning.EN_COURS)) {
                if(marche.getMontant() <= 0 || marche.getPrestataire() == null|| marche.getDelaisExecution() <=0||
                        marche.getOrdreService() == null)
                    throw new EntityNotFoundException("Veuillez compléter les informations obligatoires du marché");
                SuiviMarchesFournitures suivi = new SuiviMarchesFournitures();
                suivi.setPlanning(pmf);
                suiviRepo.save(suivi);
            }
        }
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id) {
        PlanifMarchesFournitures planning = planningRepo.getReferenceById(id);
        suiviRepo.deleteAll(suiviRepo.findAllByPlanningId(id));
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesFournitures> suiviMarchesFournitures(){
        List<SuiviMarchesFournitures> suiviList = suiviRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
        for (SuiviMarchesFournitures suivi : suiviList) {
            if(suivi.getDateReception() == null)
                suivi.setStatut(StatutCalculator.calculerStatut(suivi.getPlanning().getDateLivraison()));
        }
        return suiviList;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, String lieuReception, LocalDate dateReception, String commentaire) {
        SuiviMarchesFournitures suivi = suiviRepo.getReferenceById(id);
        if(dateReception.isAfter(LocalDate.now()))
            throw new EntityNotFoundException("La date de réception des matériels doit précéder la date du jour");
        if(dateReception.isBefore(suivi.getPlanning().getMarche().getOrdreService()))
            throw new EntityNotFoundException("La date de réception doit succéder la date d'ordre de service du marché");

        suivi.setDateReception(dateReception);
        suivi.setCommentaire(commentaire);
        suivi.setLieuReception(lieuReception);
        suivi.setTauxExecution(100);
        suivi.getPlanning().setStatut(StatutPlanning.TERMINEE);
        suiviRepo.save(suivi);
        planningRepo.save(suivi.getPlanning());
        StatutMarches sm = getStatutMarche(suivi.getPlanning().getMarche().getId());
        marchesRepo.changeStatutMarche(sm, suivi.getPlanning().getMarche().getId());
        Long idSuivi = suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId());
        switch (sm){
            case EN_PASSATION, EN_EXECUTION, EN_RESILIATION -> suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, "", null, idSuivi);
            case NON_DU, RESILIE, PLANIFIE -> suiviPTBARepo.achevementSuivi(StatutPTBA.NON_DU, "", null, idSuivi);
            case ACHEVE -> suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, dateReception, idSuivi);
        }
        entityManager.flush();
    }
}
