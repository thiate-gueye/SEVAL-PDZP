package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.activites.StatutPTBA;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.StatutCalculator;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.activites.SuiviPTBARepo;
import com.gestion.app.repository.planifications.PlanifMarchesFournituresRepo;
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
    @PersistenceContext private EntityManager entityManager;

    public List<PlanifMarchesFournitures> planifMarchesFournitures(){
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
    public void add_planning(PlanifMarchesFournitures planning) {
        Marches marche = marchesRepo.findByCode(planning.getCodeMarche());
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + planning.getCodeMarche());
        if(marche.getZone() == null)
            throw new EntityNotFoundException("Commune porteuse du marché requise pour poursuivre");
        if(marche.getTache().getResponsable() == null || marche.getTache().getResponsable().equals(""))
            throw new EntityNotFoundException("Responsable de cette sous-activité requis au niveau du PTBA");
        planning.setMarche(marche);
        planning.setNature(planning.getNature().toUpperCase());
        planning.setLieuLivraison(planning.getLieuLivraison().toUpperCase());
        PlanifMarchesFournitures p = planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());

        SuiviMarchesFournitures suivi = new SuiviMarchesFournitures();
        suivi.setPlanning(p);
        suiviRepo.save(suivi);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_planning(Long id, String code, StatutPlanning statut, String codeMarche, LocalDate dateLivraison, String lieuLivraison, double quantite, String nature) {
        Marches marche = marchesRepo.findByCode(codeMarche);
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + codeMarche);
        if(marche.getZone() == null)
            throw new EntityNotFoundException("Commune porteuse du marché requise pour poursuivre");
        PlanifMarchesFournitures planning = new PlanifMarchesFournitures();
        planning.setMarche(marche);
        planning.setId(id);
        planning.setCode(code);
        planning.setNature(nature.toUpperCase());
        planning.setLieuLivraison(lieuLivraison.toUpperCase());
        planning.setDateLivraison(dateLivraison);
        planning.setStatut(statut);
        planning.setQuantite(quantite);
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_planning(Long id) {
        PlanifMarchesFournitures planning = planningRepo.getReferenceById(id);
        suiviRepo.delete(suiviRepo.findByPlanning(planning));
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
        if(suivi.getPlanning().getMarche().getMontant() <= 0)
            throw new EntityNotFoundException("Le montant du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getPrestataire() == null)
            throw new EntityNotFoundException("L'attributaire du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getDelaisExecution() <=0)
            throw new EntityNotFoundException("Le délai d'exécution du marché requise pour poursuivre");
        if(suivi.getPlanning().getMarche().getOrdreService() == null)
            throw new EntityNotFoundException("La date d'ordre de service du marché requise pour poursuivre");
        if(dateReception.isAfter(LocalDate.now()))
            throw new EntityNotFoundException("La date de réception des matériels doit précéder la date du jour");
        if(dateReception.isBefore(suivi.getPlanning().getMarche().getOrdreService()))
            throw new EntityNotFoundException("La date de réception doit succéder la date d'ordre de service du marché");

        suivi.setDateReception(dateReception);
        suivi.setCommentaire(commentaire);
        suivi.setLieuReception(lieuReception);
        suivi.setTauxExecution(100);
        suivi.getPlanning().setStatut(StatutPlanning.ACHEVEE);
        suiviRepo.save(suivi);
        planningRepo.save(suivi.getPlanning());
        marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
        suiviPTBARepo.achevementSuivi(StatutPTBA.REALISEE, commentaire, suiviPTBARepo.getIdSuiviByIdTache(suivi.getPlanning().getMarche().getTache().getId()));
        entityManager.flush();
    }
}
