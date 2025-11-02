package com.gestion.app.controller;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.activites.Bailleurs;
import com.gestion.app.model.activites.PTBA;
import com.gestion.app.service.activites.ActivitesService;
import com.gestion.app.service.activites.PTBAService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/ptba")
public class PTBAController {
    @Autowired private PTBAService ptbaService;
    @Autowired private ActivitesService activitesService;

    @GetMapping("/")
    public String ptba(Model modal) {
        List<PTBA> ptbaList = ptbaService.ptbaList();
        List<Activites> activites = activitesService.activites();
        PTBA ptba = new PTBA();

        modal.addAttribute("ptba", ptba);
        modal.addAttribute("ptbaList", ptbaList);
        modal.addAttribute("activites", activites);
        return "activites/ptba";
    }

    @PostMapping("/ajout")
    public String add_ptba(@ModelAttribute PTBA ptba, @RequestParam(value = "bailleurs[]") List<Bailleurs> bailleurs,
                               RedirectAttributes redirectAttributes){
        try{
            ptbaService.add_ptba(ptba, bailleurs);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/ptba/";
    }

    @PostMapping("/modif")
    public String update_ptba(@RequestParam Long id, @RequestParam String codeActivite, @RequestParam String description,
                              @RequestParam int budget, @RequestParam String partiesAssocies,  RedirectAttributes redirectAttributes,
                                  @RequestParam(value = "bailleurs[]", required = false) List<Bailleurs> bailleurs){
        try{
            ptbaService.update_ptba(id, codeActivite, description, budget, partiesAssocies, bailleurs);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/ptba/";
    }

    @PostMapping("/suppression")
    public String delete_ptba(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            ptbaService.delete_ptba(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/ptba/";
    }
}
