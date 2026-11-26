package com.gestion.app.controller;


import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.planifications.PlanifMarchesFournitures;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.CategoriesInd;
import com.gestion.app.model.suivis.SuiviMarchesFournitures;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.marches.MarchesFournituresService;
import com.gestion.app.service.projet.IndicateursService;
import jakarta.persistence.EntityNotFoundException;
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
@RequestMapping("/marches/fournitures")
public class MarchesFournituresController {
    @Autowired private MarchesFournituresService marchesFournituresService;
    @Autowired private MarchesService marchesService;
    @Autowired private IndicateursService indicateursService;

    @GetMapping("/planning")
    @PreAuthorize("hasAuthority('FOURNITURES_CONSULTER')")
    public String planning(Model model){
        PlanifMarchesFournitures marcheFourniture = new PlanifMarchesFournitures();
        List<PlanifMarchesFournitures> marchesFournitures = marchesFournituresService.planifMarchesFournitures();
        List<Marches> marches = marchesService.marchesByType(TypeMarches.FOURNITURES);
        List<StatutPlanning> statuts = new ArrayList<>();
        statuts.add(StatutPlanning.PLANIFIE);
        statuts.add(StatutPlanning.EN_COURS);
        model.addAttribute("marchesFournitures", marchesFournitures);
        model.addAttribute("marcheFourniture", marcheFourniture);
        model.addAttribute("indicateurs", indicateursService.indicateurs(CategoriesInd.FOURNITURES));
        model.addAttribute("marches", marches);
        model.addAttribute("statuts", statuts);
        return "marches/fournitures/planning";
    }

    @PostMapping("/planning/ajout")
    @PreAuthorize("hasAuthority('FOURNITURES_AJOUTER')")
    public String add_planing(PlanifMarchesFournitures marcheFourniture, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.add_planning(marcheFourniture, true);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/marches/fournitures/planning";
    }

    @PostMapping("/planning/modif")
    @PreAuthorize("hasAuthority('FOURNITURES_MODIFIER')")
    public String update_planning(PlanifMarchesFournitures marcheFourniture, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.add_planning(marcheFourniture, false);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/fournitures/planning";
    }

    @PostMapping("/planning/suppression")
    @PreAuthorize("hasAuthority('FOURNITURES_SUPPRIMER')")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.delete_planning(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/marches/fournitures/planning";
    }

    @GetMapping("/execution")
    @PreAuthorize("hasAuthority('FOURNITURES_CONSULTER')")
    public String suivi(Model modal){
        SuiviMarchesFournitures suivi = new SuiviMarchesFournitures();
        List<PlanifMarchesFournitures> plannings = marchesFournituresService.planifMarchesFournitures();
        List<SuiviMarchesFournitures> suivisEnCours = marchesFournituresService.suiviMarchesFournitures();
        List<SuiviMarchesFournitures> suivisRealises = new ArrayList<>();
        for (SuiviMarchesFournitures s : suivisEnCours) {
            if(s.getDateReception() != null)
                suivisRealises.add(s);
        }
        suivisEnCours.removeAll(suivisRealises);
        modal.addAttribute("suivi", suivi);
        modal.addAttribute("suivisRealises", suivisRealises);
        modal.addAttribute("suivisEnCours", suivisEnCours);
        modal.addAttribute("plannings", plannings);
        return "marches/fournitures/execution";
    }

    @PostMapping("/execution/suivi")
    @PreAuthorize("hasAuthority('FOURNITURES_SUIVRE')")
    public String update_suivi(@RequestParam Long id, @RequestParam String lieuReception, @RequestParam LocalDate dateReception,
                               @RequestParam(required = false) String commentaire, RedirectAttributes redirectAttributes){
        try{
            marchesFournituresService.update_suivi(id, lieuReception, dateReception, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/marches/fournitures/execution";
    }

}
