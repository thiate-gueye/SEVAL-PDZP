package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.activites.SuiviPTBARepo;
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
import java.util.List;

@Service
public class MarchesConsultancesService {

    @Autowired private PlanifMarchesConsultancesRepo planningRepo;
    @Autowired private SuiviMarchesConsultancesRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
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
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new EntityNotFoundException("Responsable de cette sous-activité requis au niveau du PTBA");
        if(marcheConsultance.getDnm() != null && marcheConsultance.getDpd().isAfter(marcheConsultance.getDnm()))
            throw new EntityNotFoundException("La date de démarrage doit précéder la réception du ROM");
        if(marcheConsultance.getDrp() != null && marcheConsultance.getDnm() != null && marcheConsultance.getDnm().isAfter(marcheConsultance.getDrp()))
            throw new EntityNotFoundException("La réception du ROM doit précéder celle du rapport provisoire");
        if(marcheConsultance.getDrp() != null && marcheConsultance.getDrd() != null && marcheConsultance.getDrp().isAfter(marcheConsultance.getDrd()))
            throw new EntityNotFoundException("La réception du  rapport provisoire doit précéder celle du rapport définitif");

        marcheConsultance.setMarche(marche);
        PlanifMarchesConsultances p = planningRepo.save(marcheConsultance);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());

        SuiviMarchesConsultances suivi = new SuiviMarchesConsultances();
        suivi.setPlanning(p);
        suiviRepo.save(suivi);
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
        if(dpd.isAfter(dnm))
            throw new EntityNotFoundException("La date de démarrage doit précéder la réception du ROM");
        planning.setDnm(dnm);
        if(dnm.isAfter(drp))
            throw new EntityNotFoundException("La réception du ROM doit précéder celle du rapport provisoire");
        planning.setDrp(drp);
        if(drp.isAfter(drd))
            throw new EntityNotFoundException("La réception du  rapport provisoire doit précéder celle du rapport définitif");
        planning.setDrd(drd);
        planning.setStatut(statut);
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id){
        PlanifMarchesConsultances planning = planningRepo.getReferenceById(id);
        suiviRepo.delete(suiviRepo.findByPlanning(planning));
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
    public void update_suivi(Long id, LocalDate dd, LocalDate dnm, LocalDate drp, LocalDate drd, String commentaire) {
        SuiviMarchesConsultances suivi = suiviRepo.getReferenceById(id);

        if(suivi.getPlanning().getMarche().getMontant() <= 0)
            throw new EntityNotFoundException("Le montant du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getPrestataire() == null)
            throw new EntityNotFoundException("L'attributaire du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getDelaisExecution() <=0)
            throw new EntityNotFoundException("Le délai d'exécution du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getOrdreService() == null)
            throw new EntityNotFoundException("La date d'ordre de service du marché requise pour poursuivre");


        if(dd.isAfter(LocalDate.now()))
            throw new EntityNotFoundException("La date de démarrage doit précéder la date du jour");
        if(dd.isBefore(suivi.getPlanning().getMarche().getOrdreService()))
            throw new EntityNotFoundException("La date de démarrage doit succéder la date d'ordre de service du marché");
        if(dnm != null && dd.isAfter(dnm))
            throw new EntityNotFoundException("La date de démarrage doit précéder la réception du ROM");
        if(dnm != null && drp != null && dnm.isAfter(drp))
            throw new EntityNotFoundException("La réception du ROM doit précéder celle du rapport provisoire");
        if(drp != null && drd != null && drp.isAfter(drd))
            throw new EntityNotFoundException("La réception du  rapport provisoire doit précéder celle du rapport définitif");

        suivi.setDd(dd);
        suivi.setDnm(dnm);
        suivi.setDrp(drp);
        suivi.setDrd(drd);
        suivi.setCommentaire(commentaire);

        if(suivi.getDrd() != null) {
            suivi.setTauxExecution(100);
            planningRepo.changeStatutPlanning(StatutPlanning.ACHEVEE, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }
        else if(suivi.getDrp() != null) {
            suivi.setTauxExecution(70);
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }
        else if(suivi.getDnm() != null) {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
            suivi.setTauxExecution(20);
        }
        else {
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
            suivi.setTauxExecution(0);
        }
        suiviRepo.save(suivi);
        entityManager.flush();
    }
}
