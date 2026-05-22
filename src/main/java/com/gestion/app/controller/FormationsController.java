package com.gestion.app.controller;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.Taches;
import com.gestion.app.model.activites.TypeActivites;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.model.suivis.SuiviFormations;
import com.gestion.app.service.activites.ActivitesService;
import com.gestion.app.service.activites.PTBAService;
import com.gestion.app.service.formations.FormationsService;
import com.gestion.app.service.projet.ZonesInterventionsService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RequestMapping("/formations")
@Controller
public class FormationsController {
    @Autowired private FormationsService formationsService;
    @Autowired private ZonesInterventionsService zonesService;
    @Autowired private PTBAService ptbaService;

    @GetMapping("/planning")
    public String planning(Model modal){
        PlanifFormations formation = new PlanifFormations();
        List<PlanifFormations> formations  = formationsService.planifFormations();
        List<ZonesInterventions> zones = zonesService.zonesTrie();
        List<Taches> taches = ptbaService.tachesFormations();
        List<StatutPlanning> status = new ArrayList<>();
        status.add(StatutPlanning.NON_DU);
        status.add(StatutPlanning.PLANIFIE);
        status.add(StatutPlanning.EN_EXECUTION);

        modal.addAttribute("formation", formation);
        modal.addAttribute("formations", formations);
        modal.addAttribute("status", status);
        modal.addAttribute("zones", zones);
        modal.addAttribute("taches", taches);
        return "formations/planning";
    }

    @PostMapping("/planning/ajout")
    public String add_planning(PlanifFormations formation, RedirectAttributes redirectAttributes){
        try{
            formationsService.add_formation(formation);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/formations/planning";
    }

    @PostMapping("/planning/modif")
    public String update_planning(@RequestParam Long id, @RequestParam String code, @RequestParam String codeZone,
                                  @RequestParam StatutPlanning statut,  @RequestParam String lieu, @RequestParam int participants,
                                  @RequestParam LocalDate datePlanning, @RequestParam int nbreJour, @RequestParam String thematique,
                                  @RequestParam int  budget, @RequestParam int oldBudget, RedirectAttributes redirectAttributes){
        try{
            formationsService.update_formation(id, code, statut, codeZone, lieu, nbreJour, participants, datePlanning, thematique, budget, oldBudget);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/formations/planning";
    }

    @PostMapping("/planning/suppression")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            formationsService.delete_formation(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/formations/planning";
    }

    @GetMapping("/execution")
    public String execution(Model modal){
        List<SuiviFormations> suivisEnCours = formationsService.suiviFormation();
        List<SuiviFormations> suivisRealises = new ArrayList<>();
        for(SuiviFormations s : suivisEnCours){
            if(s.getDateFormation() != null){
                suivisRealises.add(s);
            }
        }
        suivisEnCours.removeAll(suivisRealises);
        modal.addAttribute("suivisRealises", suivisRealises);
        modal.addAttribute("suivisEnCours", suivisEnCours);
        return "formations/execution";
    }

    @PostMapping("/execution/suivis")
    public String suivi_planning(@RequestParam Long id, @RequestParam int homme, @RequestParam int femme,
                                 @RequestParam int jeune, @RequestParam LocalDate dateFormation, @RequestParam String lieu,
                                 @RequestParam String formateur, @RequestParam(required = false) String commentaire,
                                 RedirectAttributes redirectAttributes){
        try{
            formationsService.suivi_formation(id, formateur, lieu, homme, femme, jeune, dateFormation, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n'a pas pu être appliquée.");
        }

        return "redirect:/formations/execution";
    }

    @GetMapping("/decaissement")
    public String decaissement(Model modal){
        return "activites/ptba";
    }
}
