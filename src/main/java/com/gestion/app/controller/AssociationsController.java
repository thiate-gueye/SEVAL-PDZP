package com.gestion.app.controller;

import com.gestion.app.model.activites.Activites;
import com.gestion.app.model.planifications.Associations;
import com.gestion.app.model.planifications.PlanifMarchesTravaux;
import com.gestion.app.model.projet.Secteurs;
import com.gestion.app.service.marches.MarchesFournituresService;
import com.gestion.app.service.marches.MarchesTravauxService;
import com.gestion.app.service.projet.SecteursServices;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AssociationsController {

    @Autowired  private SecteursServices secteursServices;
    @Autowired  private MarchesTravauxService marchesTravauxService;
    @Autowired  private MarchesFournituresService marchesFournituresService;
    @GetMapping("/associations")
    @PreAuthorize("hasAuthority('SECTORIEL_CONSULTER')")
    public String associations(Model model){
        model.addAttribute("association", new Associations());
        model.addAttribute("associations", secteursServices.associations());
        model.addAttribute("secteurs", secteursServices.secteurs());
        model.addAttribute("planningsTravaux", marchesTravauxService.associationsTravaux());
        model.addAttribute("planningsBiens", marchesFournituresService.associationsBiens());
        return "marches/associations";
    }

    @ResponseBody
    @GetMapping("/secteurs/api")
    @PreAuthorize("hasAuthority('SECTORIEL_CONSULTER')")
    public List<Secteurs> associations(){
        return secteursServices.secteurs();
    }

    @PostMapping("/secteurs/associations/ajout")
    @PreAuthorize("hasAuthority('SECTORIEL_AJOUTER')")
    public String add_association(Associations association, @RequestParam(name = "ptravaux[]", required = false) List<Long> ptravaux,
                                  @RequestParam(name = "pbiens[]", required = false) List<Long> pbiens,   RedirectAttributes redirectAttributes){
        try{
            Long id = secteursServices.add_association(association, ptravaux, pbiens, true);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
            redirectAttributes.addFlashAttribute("selectedId", id);
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/associations";
    }

    @PostMapping("/secteurs/associations/modif")
    @PreAuthorize("hasAuthority('SECTORIEL_MODIFIER')")
    public String update_association(Associations association, @RequestParam(name = "ptravaux[]", required = false) List<Long> ptravaux,
                                     @RequestParam(name = "pbiens[]", required = false) List<Long> pbiens, RedirectAttributes redirectAttributes){
        try{
            Long id = secteursServices.add_association(association, ptravaux, pbiens, false);
            redirectAttributes.addFlashAttribute("selectedId", id);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/associations";
    }

    @PostMapping("/secteurs/associations/suppression")
    @PreAuthorize("hasAuthority('SECTORIEL_SUPPRIMER')")
    public String delete_association(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            Long selectedId = secteursServices.delete_association(id);
            redirectAttributes.addFlashAttribute("selectedId", selectedId);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/associations";
    }
}
