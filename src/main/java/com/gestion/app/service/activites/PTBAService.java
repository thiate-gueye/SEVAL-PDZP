package com.gestion.app.service.activites;

import com.gestion.app.model.activites.*;
import com.gestion.app.model.suivis.StatutCalculator;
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_ptba(PTBA ptba, List<Bailleurs> bailleurs) {
        Activites activite = activitesRepo.findByCode(ptba.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + ptba.getCodeActivite());
        boolean isSC = activite.getSousComposante() != null;
        Long totalBudget = isSC ? ptbaRepo.getAllBudgetsBySousComposanteId(activite.getSousComposante().getId()) :
                ptbaRepo.getAllBudgetsByComposanteId(activite.getComposante().getId());
        totalBudget = totalBudget != null ? totalBudget : 0L;
        Long budget = isSC ? activite.getSousComposante().getBudget() : activite.getComposante().getBudget();
        String code = isSC ? activite.getSousComposante().getCode() : ptba.getActivite().getComposante().getCode();
        String mes = isSC ? "Budget sous-composante : " +code+ " insuffisant" : "Budget composante : " +code+ " insuffisant";

        if(totalBudget + ptba.getBudget() > budget)
            throw new EntityNotFoundException(mes);

        ptba.setActivite(activite);
        ptba.setAnnee(LocalDate.now().getYear());
        ptba.setFinancements(bailleurs);

        List<TachesActivites> taches;

        switch (ptba.getType()){
            case ETUDE -> {taches = TachesActivites.etude();}
            case ATELIER -> {taches = TachesActivites.atelier();}
            case TRAVAUX -> {taches = TachesActivites.travaux();}
            case FORMATION -> {taches = TachesActivites.formation();}
            case FOURNITURE -> {taches = TachesActivites.fourniture();}
            case SUPERVISION -> {taches = TachesActivites.supervision();}
            default -> throw new IllegalArgumentException("Type PTBA inconnu");
        }

        int i=0;
        List<Taches> tacheList = new ArrayList<>();
        for (TachesActivites t: taches) {
            Taches th = createTache(t.getCode(), ptba, t.getType(), t.isSuivi(),  t.getTache(), ChronoUnit.DAYS.addTo(LocalDate.now(), i) ,
                    ChronoUnit.DAYS.addTo(LocalDate.now(), i+1), 0, t.getTaux(), t.getResultat(), t.getResponsable());

            SuiviPTBA suivi = new SuiviPTBA();
            suivi.setTache(th);
            suivi.setAnnee(ptba.getAnnee());
            suivi.setStatut(StatutPTBA.NON_DU);
            th.setSuiviTache(suivi);

            if (th.isSuivi() && (th.getType() == TypeActivites.TRAVAUX || th.getType() == TypeActivites.ETUDE || th.getType() == TypeActivites.FOURNITURE)) {
                Marches marche = new Marches();
                marche.setTache(th);
                marche.setCodeZone("-1");
                marche.setCode(th.getCode());
                marche.setMontant(th.getBudget());
                marche.setStatut(StatutMarches.NON_DU);

                switch (th.getType()) {
                    case TRAVAUX -> marche.setTypeMarche(TypeMarches.TRAVAUX);
                    case ETUDE -> marche.setTypeMarche(TypeMarches.CONSULTANCES);
                    case FOURNITURE -> marche.setTypeMarche(TypeMarches.FOURNITURES);
                }
                th.setMarche(marche);
            }
            tacheList.add(th);
            i++;
        }
        ptba.setTaches(tacheList);
        ptbaRepo.save(ptba);

        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_ptba(PTBA ptba, List<Bailleurs> bailleurs) {
        PTBA p = ptbaRepo.getReferenceById(ptba.getId());

        Activites activite = activitesRepo.findByCode(ptba.getCodeActivite());
        if(activite == null)
            throw new EntityNotFoundException("Aucune activité trouvée avec le code : " + ptba.getCodeActivite());
        ptba.setActivite(activite);
        int montant = 0;
        ptba.setTaches(p.getTaches());

        for (Taches t: ptba.getTaches()) {
            montant+=t.getBudget();
        }
        if(montant > ptba.getBudget())
            throw new EntityNotFoundException("Le budget des sous-activités dépasse celle de l'activité");

        ptba.setFinancements(bailleurs.stream().distinct().toList());
        ptba.setAnnee(p.getAnnee());
        ptba.setDateDebut(p.getDateDebut());
        ptba.setDateFin(p.getDateFin());
        ptbaRepo.save(ptba);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_ptba(Long id) {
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_tache_ptba(Long id) {
        tachesRepo.deleteById(id);
        entityManager.flush();
    }

    public List<SuiviPTBA> suiviPTBAList(Integer date) {
        List<SuiviPTBA> suiviList = suiviPTBARepo.findAllByAnnee(Objects.requireNonNullElseGet(date, () -> LocalDate.now().getYear()));
        for (SuiviPTBA suivi : suiviList) {
            if(suivi.getDateRealise() == null)
                suivi.setStatutAlert(StatutCalculator.calculerStatut(suivi.getTache().getDateFin()));
        }
        return suiviList;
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
    public List<Integer> getAllDates() {
        return ptbaRepo.getAllDates();
    }
    public List<Taches> tachesFormations() {
        List<Taches> formations = tachesRepo.findAllByTypeAndSuivi(TypeActivites.FORMATION, true);
        List<Taches> ateliers = tachesRepo.findAllByTypeAndSuivi(TypeActivites.ATELIER, true);
        formations.addAll(ateliers);
        return formations;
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
        taches.setCode(ptba.getCode()+"."+code);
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

}