package com.gestion.app.controller;

import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.CategoriesInd;
import com.gestion.app.model.suivis.SuiviMarchesConsultances;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.marches.MarchesConsultancesService;
import com.gestion.app.service.projet.IndicateursService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/marches/consultances")
public class MarchesConsultancesController {
    @Autowired private MarchesConsultancesService marchesConsultancesService;
    @Autowired private MarchesService marchesService;
    @Autowired private IndicateursService indicateursService;

    @GetMapping("/planning")
    @PreAuthorize("hasAuthority('CONSULTANCES_CONSULTER')")
    public String planning(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        List<PlanifMarchesConsultances> marchesConsultances = marchesConsultancesService.planifMarchesConsultances();
        List<Marches> marches = marchesService.marchesByTypeConst();
        List<Marches> consultances = marchesService.marchesByType(TypeMarches.CONSULTANCES);
        List<StatutPlanning> statuts = new ArrayList<>();
        statuts.add(StatutPlanning.PLANIFIE);
        statuts.add(StatutPlanning.EN_COURS);
        model.addAttribute("marchesConsultances", marchesConsultances);
        model.addAttribute("marcheConsultance", marcheConsultance);
        model.addAttribute("indicateurs", indicateursService.indicateurs(CategoriesInd.CONSULTANCES));
        model.addAttribute("consultances", consultances);
        model.addAttribute("marches", marches);
        model.addAttribute("statuts", statuts);
        return "marches/consultances/planning";
    }

    @PostMapping("/planning/ajout")
    @PreAuthorize("hasAuthority('CONSULTANCES_AJOUTER')")
    public String add_planing(PlanifMarchesConsultances planning, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.add_planning(planning, true);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/marches/consultances/planning";
    }

    @PostMapping("/planning/modif")
    @PreAuthorize("hasAuthority('CONSULTANCES_MODIFIER')")
    public String update_planning(PlanifMarchesConsultances planning, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.add_planning(planning, false);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/consultances/planning";
    }

    @PostMapping("/planning/suppression")
    @PreAuthorize("hasAuthority('CONSULTANCES_SUPPRIMER')")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.delete_planning(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/marches/consultances/planning";
    }

    @GetMapping("/execution")
    @PreAuthorize("hasAuthority('CONSULTANCES_CONSULTER')")
    public String execution(Model model) {
        SuiviMarchesConsultances suivi = new SuiviMarchesConsultances();
        List<PlanifMarchesConsultances> plannings = marchesConsultancesService.planifMarchesConsultances();
        List<SuiviMarchesConsultances> suivisEnCours = marchesConsultancesService.suiviMarchesEnCours();
        List<SuiviMarchesConsultances> suivisRealises = marchesConsultancesService.suiviMarchesRealises();
        model.addAttribute("plannings", plannings);
        model.addAttribute("suivisEnCours", suivisEnCours);
        model.addAttribute("suivisRealises", suivisRealises);
        model.addAttribute("suivi", suivi);
        return "marches/consultances/execution";
    }

    @PostMapping("/execution/suivi")
    @PreAuthorize("hasAuthority('CONSULTANCES_SUIVRE')")
    public String update_suivi(@RequestParam Long id, @RequestParam LocalDate dateReelle, @RequestParam String etape,
                               @RequestParam(required = false) String commentaire, RedirectAttributes redirectAttributes){
        try{
            marchesConsultancesService.update_suivi(id, dateReelle, etape, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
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
