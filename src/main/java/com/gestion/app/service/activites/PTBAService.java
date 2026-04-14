package com.gestion.app.service.activites;

import com.gestion.app.model.activites.*;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.suivis.StatutCalculator;
import com.gestion.app.model.suivis.SuiviFormations;
import com.gestion.app.repository.UserRepository;
import com.gestion.app.repository.activites.*;
import com.gestion.app.repository.planifications.PlanifFormationsRepo;
import com.gestion.app.repository.suivis.SuiviFormationsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class PTBAService {
    @Autowired private PTBARepo ptbaRepo;
    @Autowired private SuiviPTBARepo suiviPTBARepo;
    @Autowired private TachesRepo tachesRepo;
    @Autowired private ActivitesRepo activitesRepo;
    @Autowired private PlanifFormationsRepo formationsRepo;
    @Autowired private SuiviFormationsRepo suiviFormationsRepo;
    @Autowired private UserRepository userRepository;
    @Autowired private MarchesRepo marchesRepo;
    @PersistenceContext EntityManager entityManager;

    public List<PTBA> ptbaList(Integer date){
        return ptbaRepo.findAllByAnnee(Objects.requireNonNullElseGet(date, () -> LocalDate.now().getYear()));
    }

    public List<SuiviPTBA> suiviPTBAList(Integer date) {
        List<SuiviPTBA> suiviList = suiviPTBARepo.findAllByAnnee(Objects.requireNonNullElseGet(date, () -> LocalDate.now().getYear()));
        for (SuiviPTBA suivi : suiviList) {
            if(suivi.getDateRealise() == null)
                suivi.setStatutAlert(StatutCalculator.calculerStatut(suivi.getTache().getDateFin()));
        }
        return suiviList;
    }

    public List<Taches> tachesFormations() {
        List<Taches> formations = tachesRepo.findAllByTypeAndSuivi(TypeActivites.FORMATION, true);
        List<Taches> ateliers = tachesRepo.findAllByTypeAndSuivi(TypeActivites.ATELIER, true);
        formations.addAll(ateliers);
        return formations;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_ptba(PTBA ptba, List<Bailleurs> bailleurs) {
        Activites activite = activitesRepo.findByCode(ptba.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + ptba.getCodeActivite());
        ptba.setActivite(activite);
        ptba.setAnnee(LocalDate.now().getYear());
        ptba.setFinancements(bailleurs);

        List<TachesActivites> taches = null;
        List<Taches> tacheList = new ArrayList<>();
        List<SuiviPTBA> suiviPTBAList = new ArrayList<>();

        switch (ptba.getType()){
            case ETUDE -> {taches = TachesActivites.etude();}
            case ATELIER -> {taches = TachesActivites.atelier();}
            case TRAVAUX -> {taches = TachesActivites.travaux();}
            case FORMATION -> {taches = TachesActivites.formation();}
            case FOURNITURE -> {taches = TachesActivites.fourniture();}
        }

        int i=0;
        for (TachesActivites t: taches) {
            Taches th = createTache(t.getCode(), ptba, t.getType(), t.isSuivi(),  t.getTache(), ChronoUnit.DAYS.addTo(LocalDate.now(), i) , ChronoUnit.DAYS.addTo(LocalDate.now(), i+1), 0, t.getTaux(), t.getResultat(), t.getResponsable());
            tacheList.add(th);
            suiviPTBAList.add(new SuiviPTBA(th, LocalDate.now().getYear()));
            i++;
        }
        ptba.setTaches(tacheList);
        ptbaRepo.save(ptba);
        List<Taches> savedTaches = tachesRepo.saveAll(tacheList);
        suiviPTBARepo.saveAll(suiviPTBAList);

        for (Taches th : savedTaches) {
            if(th.isSuivi() && (th.getType().equals(TypeActivites.TRAVAUX) || th.getType().equals(TypeActivites.ETUDE) || th.getType().equals(TypeActivites.FOURNITURE)))
                createMarche(th);
        }
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_ptba(Long id, String code, String codeActivite, String description, int budget, String partiesAssocies, TypeActivites type, List<Bailleurs> bailleurs) {
        PTBA ptba = ptbaRepo.getReferenceById(id);

        Activites activite = activitesRepo.findByCode(codeActivite);
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + codeActivite);
        ptba.setActivite(activite);
        int montant = 0;
        for (Taches t: ptba.getTaches()) {
            montant+=t.getBudget();
        }
        if(montant > budget)
            throw new EntityNotFoundException("Le budget des sous-activités dépasse celle de l'activité");
        ptba.setBudget(budget);
        ptba.setCode(code);
        ptba.setDescription(description);
        ptba.setPartiesAssocies(partiesAssocies);
        ptba.setType(type);
        ptba.setFinancements(bailleurs.stream().distinct().toList());
        ptbaRepo.save(ptba);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_ptba(Long id) {
        List<Taches> taches = ptbaRepo.getReferenceById(id).getTaches();
        for (Taches tache: taches){
            marchesRepo.deleteAll(marchesRepo.findAllByTache(tache));
            suiviPTBARepo.deleteAll(suiviPTBARepo.findAllByTache(tache));
            tachesRepo.delete(tache);
        }
        ptbaRepo.deleteById(id);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_tache_ptba(Long codePTBA, TypeActivites type, boolean suivi, String tache, LocalDate dateDebut, LocalDate dateFin, int budget, int taux, String resultat) {
        PTBA ptba = ptbaRepo.getReferenceById(codePTBA);
        Taches taches = createTache("", ptba, type, suivi, tache, dateDebut, dateFin, budget, taux, resultat, "");
        tachesRepo.save(taches);
        ptba.getTaches().add(taches);
        ptbaRepo.save(ptba);
    }

    private Taches createTache(String code, PTBA ptba,  TypeActivites type, boolean suivi,  String tache, LocalDate dateDebut, LocalDate dateFin, int budget, int taux, String resultat, String responsable){
        int montant = 0;
        if(ptba.getTaches() != null){
            for (Taches t: ptba.getTaches()) {
                montant+=t.getBudget();
            }
        }

        if(montant+budget > ptba.getBudget())
            throw new EntityNotFoundException("Le budget des sous-activités dépasse celle de l'activité");
        if(dateDebut.isAfter(dateFin))
            throw new EntityNotFoundException("La date de début ne peut pas être postérieure à la date de fin");

        if(ptba.getDateDebut() == null)
            ptba.setDateDebut(dateDebut);
        if(ptba.getDateFin() == null)
            ptba.setDateFin(dateFin);
        if(ptba.getDateDebut().isAfter(dateDebut))
            ptba.setDateDebut(dateDebut);
        if(dateFin.isAfter(ptba.getDateFin()))
            ptba.setDateFin(dateFin);

        Taches taches = new Taches();
        taches.setCode(code);
        taches.setPtba(ptba);
        taches.setBudget(budget);
        taches.setTache(tache);
        taches.setTaux(taux);
        taches.setSuivi(suivi);
        taches.setType(type);
        taches.setResultat(resultat);
        taches.setDateDebut(dateDebut);
        taches.setDateFin(dateFin);
        taches.setResponsable(responsable.toUpperCase());
        return taches;
    }

    private void createMarche(Taches th) {
        Marches marche = new Marches();
        marche.setTache(th);
        marche.setCodeZone("-1");
        marche.setMontant(th.getBudget());
        marche.setCode(th.getCode());
        switch (th.getType()){
            case TRAVAUX -> marche.setTypeMarche(TypeMarches.TRAVAUX);
            case ETUDE -> marche.setTypeMarche(TypeMarches.CONSULTANCES);
            case FOURNITURE -> marche.setTypeMarche(TypeMarches.FOURNITURES);
        }
        marchesRepo.save(marche);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_tache_ptba(Long id, String tache, LocalDate dateDebut, LocalDate dateFin, int budget, int oldBudget, String responsable) {
        Taches taches = tachesRepo.getReferenceById(id);
        PTBA ptba = taches.getPtba();
        int montant = 0;
        for (Taches t: ptba.getTaches()) {
            montant+=t.getBudget();
        }
        if(montant+budget-oldBudget > ptba.getBudget())
            throw new EntityNotFoundException("Le budget des sous-activités dépasse celle de l'activité");
        if(dateDebut.isAfter(dateFin))
            throw new EntityNotFoundException("La date de début ne peut pas être postérieure à la date de fin");

        if(ptba.getDateDebut() == null)
            ptba.setDateDebut(dateDebut);
        if(ptba.getDateFin() == null)
            ptba.setDateFin(dateFin);
        if(ptba.getDateDebut().isAfter(dateDebut))
            ptba.setDateDebut(dateDebut);
        if(dateFin.isAfter(ptba.getDateFin()))
            ptba.setDateFin(dateFin);
        if(taches.isSuivi() && (taches.getType() == TypeActivites.FORMATION || taches.getType() == TypeActivites.ETUDE)){
            int budgets = 0;
            if(formationsRepo.getAllBudget(taches.getId()) != null)
                budgets = formationsRepo.getAllBudget(taches.getId());
            if(budgets > budget)
                throw new EntityNotFoundException("Le budget associé aux plannings de cette sous‑activité est plus élevé");
        }
        taches.setBudget(budget);
        taches.setTache(tache);
        taches.setResponsable(responsable.toUpperCase());
        taches.setDateDebut(dateDebut);
        taches.setDateFin(dateFin);
        tachesRepo.save(taches);
        ptba.getTaches().add(taches);
        ptbaRepo.save(ptba);
    }

    public List<Integer> getAllDates() {
        return ptbaRepo.getAllDates();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_tache_ptba(Long id) {
        tachesRepo.deleteById(id);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void suivi_ptba(Long id, StatutPTBA statut, LocalDate dateRealise, String commentaire) {
        SuiviPTBA suiviPTBA = suiviPTBARepo.getReferenceById(id);
        if(suiviPTBA.getTache().getResponsable() == null)
            throw new EntityNotFoundException("Un responsable pour cette sous-activité est requise");
        if(suiviPTBA.getTache().isSuivi()){
            if(suiviPTBA.getTache().getType().equals(TypeActivites.FORMATION))
                throw new EntityNotFoundException("Le suivi de cette sous‑activité est géré par le suivi des formations");
            if(suiviPTBA.getTache().getType().equals(TypeActivites.ATELIER))
                throw new EntityNotFoundException("Le suivi de cette sous‑activité est géré par le suivi des ateliers");
            if(suiviPTBA.getTache().getType().equals(TypeActivites.TRAVAUX))
                throw new EntityNotFoundException("Le suivi de cette sous‑activité est géré par le suivi des marchés de travaux");
            if(suiviPTBA.getTache().getType().equals(TypeActivites.FOURNITURE))
                throw new EntityNotFoundException("Le suivi de cette sous‑activité est géré par le suivi des marchés de fournitures");
            if(suiviPTBA.getTache().getType().equals(TypeActivites.ETUDE))
                throw new EntityNotFoundException("Le suivi de cette sous‑activité est géré par le suivi des marchés de consultances");
        }
        if(statut == StatutPTBA.REALISEE && dateRealise == null)
            throw new EntityNotFoundException("La date définitive est requise");
        suiviPTBA.setDateRealise(dateRealise);
        suiviPTBA.setCommentaire(commentaire);
        if(dateRealise == null)
            suiviPTBA.setStatut(statut);
        else
            suiviPTBA.setStatut(StatutPTBA.REALISEE);
        suiviPTBARepo.save(suiviPTBA);
        entityManager.flush();
    }
    public List<Integer> getAllDatesSuivi() {
        return suiviPTBARepo.getAllDates();
    }
}