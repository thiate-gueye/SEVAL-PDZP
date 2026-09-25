package com.gestion.app.controller;

import com.gestion.app.dto.SuiviMarchesTravauxDTO;
import com.gestion.app.dto.SuiviTravauxDTO;
import com.gestion.app.model.activites.Marches;
import com.gestion.app.model.activites.TypeMarches;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.planifications.StatutPlanning;
import com.gestion.app.model.projet.CategoriesInd;
import com.gestion.app.model.suivis.SuiviMarchesTravaux;
import com.gestion.app.repository.activites.TachesRepo;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.marches.MarchesTravauxService;
import com.gestion.app.service.projet.IndicateursService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/marches/travaux")
public class MarchesTravauxController {
    @Autowired private MarchesTravauxService marchesTravauxService;
    @Autowired private MarchesService marchesService;
    @Autowired private TachesRepo tachesRepo;
    @Autowired private IndicateursService indicateursService;

    @GetMapping("/planning")
    public String planning_travaux(Model model){
        PlanifMarchesTravaux marcheTravaux = new PlanifMarchesTravaux();
        List<Marches> marches = marchesService.marchesByType(TypeMarches.TRAVAUX);
        List<PlanifMarchesTravaux> marchesTravaux = marchesTravauxService.planifMarchesTravaux();
        List<StatutPlanning> statuts = new ArrayList<>();
        statuts.add(StatutPlanning.PLANIFIE);
        statuts.add(StatutPlanning.EN_COURS);

        model.addAttribute("statuts", statuts);
        model.addAttribute("marches", marches);
        model.addAttribute("indicateurs", indicateursService.indicateurs(CategoriesInd.TRAVAUX));
        model.addAttribute("marcheTravaux", marcheTravaux);
        model.addAttribute("marchesTravaux", marchesTravaux);
        return "marches/travaux/planning";
    }

    @GetMapping("/api/suivi-travaux")
    public ResponseEntity<List<SuiviTravauxDTO>> getSuiviTravaux() {
        return ResponseEntity.ok(marchesTravauxService.getSuiviTravaux());
    }

    @PostMapping("/planning/ajout")
    public String add_planning(PlanifMarchesTravaux planning, RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.add_planning(planning, true);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
            System.out.println(e.getMessage());
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
            System.out.println(e.getMessage());
        }

        return "redirect:/marches/travaux/planning";
    }

    @PostMapping("/planning/modif")
    public String update_planning(PlanifMarchesTravaux planning,  RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.add_planning(planning, false);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
            System.out.println(e.getMessage());
        }

        return "redirect:/marches/travaux/planning";
    }

    @PostMapping("/planning/suppression")
    public String delete_planning(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.delete_planning(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
            System.out.println(e.getMessage());
        }

        return "redirect:/marches/travaux/planning";
    }

    @ResponseBody
    @GetMapping("/suivi")
    public List<SuiviMarchesTravauxDTO> getSuivis() {
        return marchesTravauxService.getSuivis();
    }

    @ResponseBody
    @GetMapping("/updateTaux")
    public void updateTaux(@RequestParam(required = false) Long id,  @RequestParam int annee,  @RequestParam int mois,
                           @RequestParam double taux, @RequestParam Long suivi) {
        marchesTravauxService.updateTaux(id, annee, mois, taux, suivi);
    }

    @GetMapping("/execution")
    public String suivi_travaux(Model model){
        SuiviMarchesTravaux suivi = new SuiviMarchesTravaux();
        List<PlanifMarchesTravaux> plannings = marchesTravauxService.newPlanifMT();
        //List<SuiviMarchesTravaux> suivis = marchesTravauxService.suiviMarchesTravaux();
        List<String> regions = marchesTravauxService.getAllRegions();

        model.addAttribute("suivi", suivi);
        model.addAttribute("regions", regions);
        model.addAttribute("plannings", plannings);
        return "marches/travaux/execution";
    }

    @PostMapping("/api/execution/ajout")
    @ResponseBody
    public ResponseEntity<?> add_suivi_api(@RequestParam("id") Long id) {
        try {
            marchesTravauxService.add_suivi(id);
            return ResponseEntity.ok().body(Map.of("success", true,"message", "Le suivi a été ajouté avec succès."));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false,"message", e.getMessage()));
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false,"message", "Ce planning fait déjà l'objet d'un suivi mensuel."));
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false,"message", "Impossible d'ajouter l’élément."));
        }
    }

    /*@PostMapping("/execution/ajout")
    public String add_suvi(SuiviMarchesTravaux suivi, RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.add_suivi(suivi);
            redirectAttributes.addFlashAttribute("successMessage", "L'élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce planning fait déjà l'objet d'un suivi mensuel.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d'ajouter l’élément.");
        }

        return "redirect:/marches/travaux/execution";
    }*/

    @PostMapping("/execution/modif")
    public String update_suivi(@RequestParam Long id, @RequestParam String code,  @RequestParam String codePlanning,
                               @RequestParam(required = false) String commentaire, @RequestParam double taux,  RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.update_suivi(id, code, codePlanning, taux, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
            System.out.println(e.getMessage());
        }

        return "redirect:/marches/travaux/execution";
    }

    @PostMapping("/execution/suppression")
    public String delete_suivi(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesTravauxService.delete_suivi(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
            System.out.println(e.getMessage());
        }
        return "redirect:/marches/travaux/execution";
    }
}
