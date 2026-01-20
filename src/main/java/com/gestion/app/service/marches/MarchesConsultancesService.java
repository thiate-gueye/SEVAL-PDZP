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
import com.gestion.app.repository.suivis.SuiviMarchesConsultancesRepo;
import jakarta.persistence.EntityManager;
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
        else
            return StatutMarches.NON_DU;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesConsultances marcheConsultance) {
        Marches marche = marchesRepo.findByCode(marcheConsultance.getCodeMarche());
        if(marche == null)
            throw new RuntimeException("Aucun marché trouvé avec le code : " + marcheConsultance.getMarche());
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new RuntimeException("Responsable de cette sous-activité requis au niveau du PTBA");
        if(marcheConsultance.getDnm() != null && marcheConsultance.getDpd().isAfter(marcheConsultance.getDnm()))
            throw new RuntimeException("La date de démarrage doit précéder la réception du ROM");
        if(marcheConsultance.getDrp() != null && marcheConsultance.getDnm() != null && marcheConsultance.getDnm().isAfter(marcheConsultance.getDrp()))
            throw new RuntimeException("La réception du ROM doit précéder celle du rapport provisoire");
        if(marcheConsultance.getDrp() != null && marcheConsultance.getDrd() != null && marcheConsultance.getDrp().isAfter(marcheConsultance.getDrd()))
            throw new RuntimeException("La réception du  rapport provisoire doit précéder celle du rapport définitif");

        marcheConsultance.setMarche(marche);
        PlanifMarchesConsultances p = planningRepo.save(marcheConsultance);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());

        List<SuiviMarchesConsultances> suiviList = new ArrayList<>();
        suiviList.add(createSuivi(p, "Démarrage", marcheConsultance.getDpd()));
        suiviList.add(createSuivi(p, "Note méthodologique", marcheConsultance.getDnm()));
        suiviList.add(createSuivi(p, "Rapport provisoire", marcheConsultance.getDrp()));
        suiviList.add(createSuivi(p, "Rapport définitif", marcheConsultance.getDrd()));
        suiviRepo.saveAll(suiviList);
        entityManager.flush();
    }

    private SuiviMarchesConsultances createSuivi(PlanifMarchesConsultances p, String etape, LocalDate echeance) {
        SuiviMarchesConsultances suivi = new SuiviMarchesConsultances();
        suivi.setPlanning(p);
        suivi.setEtape(etape);
        suivi.setStatut(StatutCalculator.calculerStatut(echeance));
        return suivi;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_planning(Long id, String code, StatutPlanning statut, String codeMarche, LocalDate dpd, LocalDate dnm, LocalDate drp, LocalDate drd) {
        Marches marche = marchesRepo.findByCode(codeMarche);
        if(marche == null)
            throw new RuntimeException("Aucun marché trouvé avec le code : " + codeMarche);
        PlanifMarchesConsultances planning = new PlanifMarchesConsultances();
        planning.setId(id);
        planning.setCode(code);
        planning.setMarche(marche);
        planning.setDpd(dpd);
        if(dpd.isAfter(dnm))
            throw new RuntimeException("La date de démarrage doit précéder la réception du ROM");
        planning.setDnm(dnm);
        if(dnm.isAfter(drp))
            throw new RuntimeException("La réception du ROM doit précéder celle du rapport provisoire");
        planning.setDrp(drp);
        if(drp.isAfter(drd))
            throw new RuntimeException("La réception du  rapport provisoire doit précéder celle du rapport définitif");
        planning.setDrd(drd);
        planning.setStatut(statut);
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id){
        PlanifMarchesConsultances planning = planningRepo.getReferenceById(id);
        suiviRepo.deleteAll(suiviRepo.findByPlanning(planning));
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesConsultances> suiviMarchesConsultances() {
        List<SuiviMarchesConsultances> suiviList = suiviRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
        List<SuiviMarchesConsultances> suiviList1 = new ArrayList<>();
        for (SuiviMarchesConsultances suivi : suiviList) {
            if(suivi.getDateReelle() == null)
                suivi.setStatut(StatutCalculator.calculerStatut(suivi.getDatePrevue(suivi.getEtape())));
            if(suivi.getDateReelle() == null)
                suiviList1.add(suivi);
        }
        return suiviList1;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, LocalDate dateReelle, String etape, String commentaire) {
        SuiviMarchesConsultances suivi = suiviRepo.getReferenceById(id);

        if(suivi.getPlanning().getMarche().getMontant() <= 0)
            throw new RuntimeException("Le montant du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getPrestataire() == null)
            throw new RuntimeException("L'attributaire du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getDelaisExecution() <=0)
            throw new RuntimeException("Le délai d'exécution du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getOrdreService() == null)
            throw new RuntimeException("La date d'ordre de service du marché requise pour poursuivre");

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
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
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
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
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
            planningRepo.changeStatutPlanning(StatutPlanning.EN_EXECUTION, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.EN_COURS, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        if(etape.equals("Rapport définitif")){
            LocalDate drp = suiviRepo.findDateByEtape(suivi.getPlanning().getId(), "Rapport provisoire");

            if(drp == null)
                throw new RuntimeException("La date de réception du rapport provisoire requise");
            if(dateReelle.isAfter(LocalDate.now()))
                throw new RuntimeException("La réception du définitif provisoire doit précéder la date du jour");
            if(drp.isAfter(dateReelle))
                throw new RuntimeException("La réception du rapport provisoire doit précéder celle du rapport définitif");

            suivi.setDateReelle(dateReelle);
            suivi.setCommentaire(commentaire);
            suiviRepo.save(suivi);
           planningRepo.changeStatutPlanning(StatutPlanning.ACHEVEE, suivi.getPlanning().getId());
            marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
            suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        }

        entityManager.flush();
    }
}