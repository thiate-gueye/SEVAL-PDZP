package com.gestion.app.controller;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.TypeActivites;
import com.gestion.app.model.planifications.PlanifFormations;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.service.activites.ActivitesService;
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
import java.util.List;

@RequestMapping("/formations")
@Controller
public class FormationsController {
    @Autowired private FormationsService formationsService;
    @Autowired private ZonesInterventionsService zonesService;
    @Autowired private ActivitesService activitesService;

    @GetMapping("/planning")
    public String planning(Model modal){
        PlanifFormations formation = new PlanifFormations();
        List<PlanifFormations> formations  = formationsService.planifFormations();
        List<ZonesInterventions> zones = zonesService.zonesTrie();
        List<Activites> activites = activitesService.activitesByType(TypeActivites.FORMATION);

        modal.addAttribute("formation", formation);
        modal.addAttribute("formations", formations);
        modal.addAttribute("zones", zones);
        modal.addAttribute("activites", activites);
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
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/formations/planning";
    }

    @PostMapping("/planning/modif")
    public String update_planning(@RequestParam Long id, @RequestParam String code, @RequestParam String codeZone
            , @RequestParam String codeActivite, @RequestParam String thematique, @RequestParam StatutPlanning statut,
                                  @RequestParam String financement, @RequestParam int participants, @RequestParam double budget,
                                  @RequestParam int nbreJour, @RequestParam LocalDate dateFormation, RedirectAttributes redirectAttributes){
        try{
            formationsService.update_formation(id, code, statut, thematique, codeActivite, codeZone, financement, nbreJour,
                    participants, budget,dateFormation);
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
            formationsService.delete_activite(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/formations/planning";
    }

    @GetMapping("/execution")
    public String execution(Model modal){
        return "formations/execution";
    }

    @GetMapping("/decaissement")
    public String decaissement(Model modal){
        return "formations/decaissement";
    }
}
