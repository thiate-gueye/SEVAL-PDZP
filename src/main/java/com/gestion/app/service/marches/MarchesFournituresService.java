package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import com.gestion.app.repository.activites.MarchesRepo;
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
        else if (status.contains(StatutPlanning.ANNULEE))
            return StatutMarches.EN_RESILIATION;
        else
            return StatutMarches.NON_DU;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_planning(PlanifMarchesFournitures planning) {
        Marches marche = marchesRepo.findByCode(planning.getCodeMarche());
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + planning.getCodeMarche());
        planning.setMarche(marche);
        planning.setNature(planning.getNature().toUpperCase());
        planning.setLieuLivraison(planning.getLieuLivraison().toUpperCase());
        planningRepo.save(planning);
        marchesRepo.changeStatutMarche(getStatutMarche(marche.getId()), marche.getId());
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_planning(Long id, String code, StatutPlanning statut, String codeMarche, LocalDate dateLivraison, String lieuLivraison, double quantite, String nature) {
        Marches marche = marchesRepo.findByCode(codeMarche);
        if(marche == null)
            throw new EntityNotFoundException("Aucun marché trouvé avec le code : " + codeMarche);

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
        planningRepo.deleteById(id);
        marchesRepo.changeStatutMarche(getStatutMarche(planning.getMarche().getId()), planning.getMarche().getId());
        entityManager.flush();
    }

    public List<SuiviMarchesFournitures> suiviMarchesFournitures(){
        return suiviRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

}
