package com.gestion.app.controller;

import com.gestion.app.model.activites.*;
import com.gestion.app.model.projet.*;
import com.gestion.app.service.activites.ActivitesService;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.activites.PTBAService;
import com.gestion.app.service.projet.PrestatairesService;
import com.gestion.app.service.projet.StructureService;
import com.gestion.app.service.projet.ZonesInterventionsService;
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
@RequestMapping("/activites")
public class ActivitesController {

    @Autowired private MarchesService marchesService;
    @Autowired private ActivitesService activitesService;
    @Autowired private PTBAService ptbaService;
    @Autowired private StructureService structureService;
    @Autowired private PrestatairesService prestatairesService;
    @Autowired private ZonesInterventionsService zonesService;
    @GetMapping("/strategies")
    @PreAuthorize("hasAuthority('STRATEGIES_CONSULTER')")
    public String activites(Model modal){
        List<Activites> activites = activitesService.activites();
        List<Composantes> composantes = structureService.composantes();
        List<SousComposantes> sous_composantes = structureService.sous_composantes();
        Activites activite = new Activites();
        modal.addAttribute("activite", activite);
        modal.addAttribute("activites", activites);
        modal.addAttribute("composantes", composantes);
        modal.addAttribute("sous_composantes", sous_composantes);
        return "activites/activites";
    }

    @PostMapping("/strategies/ajout")
    @PreAuthorize("hasAuthority('STRATEGIES_AJOUTER')")
    public String add_activite(@ModelAttribute Activites activite, RedirectAttributes redirectAttributes){
        try{
            activitesService.add_activite(activite);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/activites/strategies";
    }

    @PostMapping("/strategies/modif")
    @PreAuthorize("hasAuthority('STRATEGIES_MODIFIER')")
    public String update_activite(@ModelAttribute Activites activite, RedirectAttributes redirectAttributes){
        try{
            activitesService.add_activite(activite);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/activites/strategies";
    }

    @PostMapping("/strategies/suppression")
    @PreAuthorize("hasAuthority('STRATEGIES_SUPPRIMER')")
    public String delete_activite(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            activitesService.delete_activite(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/activites/strategies";
    }

    @GetMapping("/marches")
    @PreAuthorize("hasAuthority('MARCHES_CONSULTER')")
    public String marches(Model modal){
        List<Marches> marches = marchesService.marches();
        List<ZonesInterventions> zones = zonesService.zonesTrie();
        List<Prestataires> prestataires = prestatairesService.prestataires();
        List<StatutMarches> statuts = new ArrayList<>();
        statuts.add(StatutMarches.NON_DU);
        statuts.add(StatutMarches.EN_PASSATION);
        statuts.add(StatutMarches.PLANIFIE);
        statuts.add(StatutMarches.EN_EXECUTION);
        statuts.add(StatutMarches.RESILIE);
        modal.addAttribute("zones", zones);
        modal.addAttribute("statuts", statuts);
        modal.addAttribute("marches", marches);
        modal.addAttribute("prestataires", prestataires);
        return "activites/marches";
    }

    private String add_marche(@ModelAttribute Marches marche, RedirectAttributes redirectAttributes){
        try{
            marchesService.add_marche(marche);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/activites/marches";
    }

    @PostMapping("/marches/modif")
    @PreAuthorize("hasAuthority('MARCHES_MODIFIER')")
    public String update_marche(@RequestParam Long id, @RequestParam String code, @RequestParam(required = false) Long codeBAD,
                                @RequestParam(required = false) String codeZone, @RequestParam Long codeTache, @RequestParam(required = false) LocalDate ordreService,
                                @RequestParam(required = false) LocalDate cloture, @RequestParam double montant, @RequestParam String codePresta, @RequestParam int delaisExecution,
                                @RequestParam StatutMarches statut, @RequestParam(required = false) String commentaire, RedirectAttributes redirectAttributes){
        try{
            marchesService.update_marche(id, code, codeBAD, codeZone, codeTache,ordreService, cloture, montant,codePresta,
                    delaisExecution,statut, commentaire);

            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/activites/marches";
    }

    private String delete_marche(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesService.delete_marche(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/activites/marches";
    }
}
