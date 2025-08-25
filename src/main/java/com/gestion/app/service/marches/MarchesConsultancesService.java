package com.gestion.app.service.marches;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.StatutMarches;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.repository.activites.MarchesRepo;
import com.gestion.app.repository.planifications.PlanifMarchesConsultancesRepo;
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
}
