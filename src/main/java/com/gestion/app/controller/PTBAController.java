package com.gestion.app.controller;

import com.gestion.app.model.User;
import com.gestion.app.model.activites.*;
import com.gestion.app.service.UserService;
import com.gestion.app.service.activites.ActivitesService;
import com.gestion.app.service.activites.PTBAService;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/ptba")
public class PTBAController {
    @Autowired private PTBAService ptbaService;
    @Autowired private ActivitesService activitesService;
    @Autowired private UserService userService;
    @Autowired private ZonesInterventionsService zoneService;

    @GetMapping("/")
    @PreAuthorize("hasAuthority('PTBA_CONSULTER')")
    public String ptba(Model modal, @RequestParam(required = false) Integer date) {
        List<PTBA> ptbaList = ptbaService.ptbaList(date);
        List<Activites> activites = activitesService.activites();
        List<Integer> dates = ptbaService.getAllDates();
        List<String> regions = zoneService.getRegions();
        if(!dates.contains(LocalDate.now().getYear()))
            dates.add(0, LocalDate.now().getYear());
        for (PTBA p:ptbaList)
            p.setDuree(ChronoUnit.DAYS.between(p.getDateDebut(), p.getDateFin()));
        modal.addAttribute("ptba", new PTBA());
        modal.addAttribute("ptbaList", ptbaList);
        modal.addAttribute("activites", activites);
        modal.addAttribute("regions", regions);
        modal.addAttribute("date", date);
        modal.addAttribute("dates", dates);
        modal.addAttribute("now", LocalDate.now().getYear());
        return "activites/ptba";
    }

    @GetMapping("/suivis")
    @PreAuthorize("hasAuthority('PTBA_CONSULTER')")
    public String suivis_ptba(Model modal,  @RequestParam(required = false) Integer date) {
        List<SuiviPTBA> suivisEnCours = ptbaService.suiviPTBAList(date);
        List<SuiviPTBA> suivisRealises = new ArrayList<>();
        for(SuiviPTBA s : suivisEnCours){
            if(s.getDateRealise() != null)
                suivisRealises.add(s);
        }
        List<Integer> dates = ptbaService.getAllDates();
        if(!dates.contains(LocalDate.now().getYear()))
            dates.add(0, LocalDate.now().getYear());
        suivisEnCours.removeAll(suivisRealises);
        modal.addAttribute("date", date);
        modal.addAttribute("dates", dates);
        modal.addAttribute("now", LocalDate.now().getYear());
        modal.addAttribute("suivisRealises", suivisRealises);
        modal.addAttribute("suivisEnCours", suivisEnCours);
        return "activites/suivi-ptba";
    }

    @PostMapping("/ajout")
    @PreAuthorize("hasAuthority('PTBA_AJOUTER')")
    public String add_ptba(@ModelAttribute PTBA ptba, @RequestParam(value = "bailleurs[]") List<Bailleurs> bailleurs,
                               RedirectAttributes redirectAttributes){
        try{
            ptbaService.add_ptba(ptba, bailleurs);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Le code "+ptba.getCode()+" est déjà utilisé");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/modif")
    @PreAuthorize("hasAuthority('PTBA_MODIFIER')")
    public String update_ptba(@ModelAttribute PTBA ptba, @RequestParam(value = "bailleurs[]", required = false) List<Bailleurs> bailleurs,
                              RedirectAttributes redirectAttributes){
        try{
            ptbaService.update_ptba(ptba, bailleurs);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Le code "+ptba.getCode()+" est déjà utilisé");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/approuve")
    @PreAuthorize("hasAuthority('PTBA_APPROUVER')")
    public String approuve_ptba(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            ptbaService.approuve_ptba(id);
            redirectAttributes.addFlashAttribute("successMessage", "Activité approuvée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de l'approbation. Veuillez réessayer.");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/suppression")
    @PreAuthorize("hasAuthority('PTBA_SUPPRIMER')")
    public String delete_ptba(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            ptbaService.delete_ptba(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cette activité est associée à au moins une planification");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/taches/ajout")
    @PreAuthorize("hasAuthority('PTBA_AJOUTER')")
    public String add_tache_ptba(@RequestParam Long codePTBA, @RequestParam String tache, @RequestParam LocalDate dateDebut,
                                 @RequestParam LocalDate dateFin, @RequestParam int budget, @RequestParam boolean suivi, @RequestParam int taux,
                                 @RequestParam TypeActivites type, @RequestParam String resultat, RedirectAttributes redirectAttributes){
        try{
            ptbaService.add_tache_ptba(codePTBA, type, suivi, tache, dateDebut, dateFin, budget, taux, resultat);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/taches/modif")
    @PreAuthorize("hasAuthority('PTBA_MODIFIER')")
    public String update_tache_ptba(@RequestParam Long id, @RequestParam String tache, @RequestParam LocalDate dateDebut,
                                    @RequestParam LocalDate dateFin, @RequestParam int budget, @RequestParam int oldBudget,
                                    @RequestParam String responsable, RedirectAttributes redirectAttributes){
        try{
            ptbaService.update_tache_ptba(id, tache, dateDebut, dateFin, budget, oldBudget, responsable);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/ptba/";
    }

    @PostMapping("/taches/suivi")
    @PreAuthorize("hasAuthority('PTBA_SUIVRE')")
    public String suivi_ptba(@RequestParam Long id, @RequestParam(required = false) LocalDate dateRealise,
                             @RequestParam(required = false)  String commentaire, @RequestParam StatutPTBA statut,
                             RedirectAttributes redirectAttributes){
        try{
            ptbaService.suivi_ptba(id, statut, dateRealise, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/ptba/suivis";
    }

    @PostMapping("/taches/suppression")
    @PreAuthorize("hasAuthority('PTBA_SUPPRIMER')")
    public String delete_tache_ptba(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            ptbaService.delete_tache_ptba(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/ptba/";
    }
}