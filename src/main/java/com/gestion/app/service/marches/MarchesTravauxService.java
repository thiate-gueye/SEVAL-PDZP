package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.planifications.PlanifMarchesTravauxRepo;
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
import java.util.List;
import java.util.Locale;

@Service
public class MarchesTravauxService {

    @Autowired private PlanifMarchesTravauxRepo planningRepo;
    @Autowired private SuiviMarchesTravauxRepo suiviRepo;
    @Autowired private MarchesRepo marchesRepo;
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

    private StatutPlanning getStatutPlanning(Long id){
        Double taux = suiviRepo.getTaux(id);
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
            throw new EntityNotFoundException("Commune porteuse du marché requise pour poursuivre");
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
            throw new EntityNotFoundException("Commune porteuse du marché requise pour poursuivre");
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
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesTravaux> suiviMarchesTravaux(){
        return suiviRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_suivi(SuiviMarchesTravaux suivi) {
        PlanifMarchesTravaux planning = planningRepo.findByCode(suivi.getCodePlanning());
        if (planning == null) {
            throw new EntityNotFoundException("Aucun planning trouvé avec le code : " + suivi.getCodePlanning());
        }
        if(planning.getMarche().getMontant() <= 0)
            throw new EntityNotFoundException("Le montant du marché requise pour poursuivre");
        if(planning.getMarche().getPrestataire() == null)
            throw new EntityNotFoundException("L'attributaire du marché requise pour poursuivre");
        if(planning.getMarche().getDelaisExecution() <=0)
            throw new EntityNotFoundException("Le délai d'exécution du marché requise pour poursuivre");
        if(planning.getMarche().getOrdreService() == null)
            throw new EntityNotFoundException("La date d'ordre de service du marché requise pour poursuivre");

        LocalDate currentDate = LocalDate.now();
        String code = "S_"+suivi.getCodePlanning()+"_"+currentDate.getMonthValue()+"_"+currentDate.getYear();
        suivi.setCode(code);
        suivi.setPlanning(planning);
        suivi.setDateSuivi(currentDate);
        suivi.setAnnee(currentDate.getYear());
        suivi.setMois(currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase());
        suiviRepo.save(suivi);
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getPlanning().getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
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
        suivi.setCode(code);
        suivi.setPlanning(planning);
        suivi.setTauxExecution(taux);
        suivi.setCommentaire(commentaire);
        suivi.setDateSuivi(currentDate);
        suivi.setAnnee(currentDate.getYear());
        suivi.setMois(currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase());
        suiviRepo.save(suivi);
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getPlanning().getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_suivi(Long id){
        SuiviMarchesTravaux suivi = suiviRepo.getReferenceById(id);
        suiviRepo.deleteById(id);
        planningRepo.changeStatutPlanning(getStatutPlanning(suivi.getPlanning().getId()), suivi.getPlanning().getId());
        marchesRepo.changeStatutMarche(getStatutMarche(suivi.getPlanning().getMarche().getId()), suivi.getPlanning().getMarche().getId());
        entityManager.flush();
    }

}
