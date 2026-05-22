package com.gestion.app.controller;


import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.marches.MarchesFournituresService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/marches/fournitures")
public class MarchesFournituresController {
    @Autowired private MarchesFournituresService marchesFournituresService;
    @Autowired private MarchesService marchesService;

    @GetMapping("/planning")
    public String planning(Model model){
        PlanifMarchesFournitures marcheFourniture = new PlanifMarchesFournitures();
        List<PlanifMarchesFournitures> marchesFournitures = marchesFournituresService.planifMarchesFournitures();
        List<Marches> marches = marchesService.marchesByType(TypeMarches.FOURNITURES);
        List<StatutPlanning> statuts = new ArrayList<>();
        statuts.add(StatutPlanning.NON_DU);
        statuts.add(StatutPlanning.PLANIFIE);
        statuts.add(StatutPlanning.EN_EXECUTION);

        model.addAttribute("marchesFournitures", marchesFournitures);
        model.addAttribute("marcheFourniture", marcheFourniture);
        model.addAttribute("marches", marches);
        model.addAttribute("statuts", statuts);
        return "marches/fournitures/planning";
    }

    @PostMapping("/planning/ajout")
    public String add_planing(@ModelAttribute PlanifMarchesFournitures marcheFourniture, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.add_planning(marcheFourniture);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
            System.out.println(e.getClass());
            System.out.println(e.getMessage());
        }
        return "redirect:/marches/fournitures/planning";
    }

    @PostMapping("/planning/modif")
    public String update_planning(@RequestParam Long id, @RequestParam String code, @RequestParam LocalDate dateLivraison,
                                  @RequestParam String nature, @RequestParam String lieuLivraison, @RequestParam double quantite,
                                  @RequestParam StatutPlanning statut, @RequestParam String codeMarche, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.update_planning(id, code, statut, codeMarche, dateLivraison, lieuLivraison, quantite, nature);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/fournitures/planning";
    }

    @PostMapping("/planning/suppression")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.delete_planning(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/marches/fournitures/planning";
    }

    @GetMapping("/execution")
    public String suivi(Model modal){
        SuiviMarchesFournitures suivi = new SuiviMarchesFournitures();
        List<PlanifMarchesFournitures> plannings = marchesFournituresService.planifMarchesFournitures();
        List<SuiviMarchesFournitures> suivisEnCours = marchesFournituresService.suiviMarchesFournitures();
        List<SuiviMarchesFournitures> suivisRealises = new ArrayList<>();
        for (SuiviMarchesFournitures s : suivisEnCours) {
            if(s.getDateReception() != null){
                suivisRealises.add(s);
            }
        }
        suivisEnCours.removeAll(suivisRealises);

        modal.addAttribute("suivi", suivi);
        modal.addAttribute("suivisRealises", suivisRealises);
        modal.addAttribute("suivisEnCours", suivisEnCours);
        modal.addAttribute("plannings", plannings);
        return "marches/fournitures/execution";
    }

    @PostMapping("/execution/suivi")
    public String update_suivi(@RequestParam Long id, @RequestParam String lieuReception, @RequestParam LocalDate dateReception,
                               @RequestParam(required = false) String commentaire, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.update_suivi(id, lieuReception, dateReception, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/fournitures/execution";
    }

}
