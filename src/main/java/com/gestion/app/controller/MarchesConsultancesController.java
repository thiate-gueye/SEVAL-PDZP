package com.gestion.app.controller;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.repository.planifications.PlanifMarchesConsultancesRepo;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.marches.MarchesConsultancesService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/marches/consultances")
public class MarchesConsultancesController {

    @Autowired private MarchesConsultancesService marchesConsultancesService;
    @Autowired private MarchesService marchesService;

    @GetMapping("/planning")
    public String planning(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        List<PlanifMarchesConsultances> marchesConsultances = marchesConsultancesService.planifMarchesConsultances();
        List<Marches> marches = marchesService.marchesByType(TypeMarches.CONSULTANCES);

        model.addAttribute("marchesConsultances", marchesConsultances);
        model.addAttribute("marcheConsultance", marcheConsultance);
        model.addAttribute("marches", marches);
        return "marches/consultances/planning";
    }

    @PostMapping("/planning/ajout")
    public String add_planing(@ModelAttribute PlanifMarchesConsultances planning, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.add_planning(planning);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/marches/consultances/planning";
    }

    @PostMapping("/planning/modif")
    public String update_planning(@RequestParam Long id, @RequestParam String code, @RequestParam LocalDate dpd,
                                  @RequestParam LocalDate dnm, @RequestParam LocalDate drp, @RequestParam LocalDate drd,
                                  @RequestParam StatutPlanning statut, @RequestParam String codeMarche, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.update_planning(id, code, statut, codeMarche, dpd, dnm, drp, drd);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/consultances/planning";
    }

    @PostMapping("/planning/suppression")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.delete_planning(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/marches/consultances/planning";
    }

    @GetMapping("/execution")
    public String execution(Model model) {
        SuiviMarchesConsultances suivi = new SuiviMarchesConsultances();
        List<PlanifMarchesConsultances> plannings = marchesConsultancesService.planifMarchesConsultances();
        List<SuiviMarchesConsultances> suivis = marchesConsultancesService.suiviMarchesConsultances();

        model.addAttribute("plannings", plannings);
        model.addAttribute("suivis", suivis);
        model.addAttribute("suivi", suivi);

        return "marches/consultances/execution";
    }

    @PostMapping("/execution/ajout")
    public String add_suivi(@ModelAttribute SuiviMarchesConsultances suivi, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.add_suivi(suivi);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/marches/consultances/execution";
    }

    @PostMapping("/execution/modif")
    public String update_suivi(@RequestParam Long id, @RequestParam String codePlanning, @RequestParam LocalDate dd,
                               @RequestParam(required = false) LocalDate dnm, @RequestParam(required = false) LocalDate drp,
                               @RequestParam(required = false) LocalDate drd,@RequestParam(required = false) String commentaire,
                               RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.update_suivi(id, codePlanning, dd, dnm, drp, drd, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/consultances/execution";
    }

    @PostMapping("/execution/suppression")
    public String delete_suivi(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.delete_suivi(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/marches/consultances/execution";
    }

    @GetMapping("/decaissement")
    public String decaissement(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        model.addAttribute("marcheConsultance", marcheConsultance);
        return "marches/consultances/decaissement";
    }


}
