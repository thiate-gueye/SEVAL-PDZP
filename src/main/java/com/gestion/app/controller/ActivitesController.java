package com.gestion.app.controller;

import com.gestion.app.model.activites.*;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.Prestataires;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.service.activites.ActivitesService;
import com.gestion.app.service.activites.MarchesService;
import com.gestion.app.service.projet.IndicateursService;
import com.gestion.app.service.projet.PrestatairesService;
import com.gestion.app.service.projet.StructureService;
import com.gestion.app.service.projet.ZonesInterventionsService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/activites")
public class ActivitesController {

    @Autowired private MarchesService marchesService;
    @Autowired private ActivitesService activitesService;
    @Autowired private StructureService structureService;
    @Autowired private PrestatairesService prestatairesService;
    @Autowired private IndicateursService indicateursService;
    @Autowired private ZonesInterventionsService zonesService;
    @GetMapping("/activites")
    public String activites(Model modal){
        List<Activites> activites = activitesService.activites();
        List<SousComposantes> sous_composantes = structureService.sous_composantes();
        List<Indicateurs> indicateurs = indicateursService.indicateurs();
        Activites activite = new Activites();

        modal.addAttribute("activite", activite);
        modal.addAttribute("activites", activites);
        modal.addAttribute("indicateurs", indicateurs);
        modal.addAttribute("sous_composantes", sous_composantes);


        return "activites/activites";
    }

    @PostMapping("/activites/ajout")
    public String add_activite(@ModelAttribute Activites activite, @RequestParam(value = "indicateurList[]", required = false) List<String> indicateurList,
                               RedirectAttributes redirectAttributes){
        try{
            activitesService.add_activite(activite, indicateurList);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/activites/activites";
    }

    @PostMapping("/activites/modif")
    public String update_activite(@RequestParam Long id, @RequestParam String code, @RequestParam String sous_composante,
                                  @RequestParam TypeActivites type, @RequestParam String libelle, RedirectAttributes redirectAttributes,
                                  @RequestParam(value = "indicateurList[]", required = false) List<String> indicateurList){
        try{
            activitesService.update_activite(id, code, sous_composante, type, libelle, indicateurList);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/activites/activites";
    }

    @PostMapping("/activites/suppression")
    public String delete_activite(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            activitesService.delete_activite(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/activites/activites";
    }


    @GetMapping("/marches")
    public String marches(Model modal){
        Marches marche = new Marches();
        List<Marches> marches = marchesService.marches();
        List<ZonesInterventions> zones = zonesService.zonesTrie();
        List<Activites> activites = activitesService.activitesByType(TypeActivites.MARCHE);
        List<Prestataires> prestataires = prestatairesService.prestataires();

        modal.addAttribute("zones", zones);
        modal.addAttribute("marche", marche);
        modal.addAttribute("activites", activites);
        modal.addAttribute("marches", marches);
        modal.addAttribute("prestataires", prestataires);

        return "activites/marches";
    }

    @PostMapping("/marches/ajout")
    public String add_marche(@ModelAttribute Marches marche, RedirectAttributes redirectAttributes){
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
    public String update_marche(@RequestParam Long id, @RequestParam String code, @RequestParam(required = false) Long codeBAD, @RequestParam TypeMarches typeMarche,
                                @RequestParam(required = false) String codeZone, @RequestParam String codeActivite, @RequestParam String designation,
                                @RequestParam(required = false) LocalDate ordreService, @RequestParam(required = false) LocalDate cloture, @RequestParam double montant,
                                @RequestParam String codePresta, @RequestParam String sourceFinancement, @RequestParam int delaisExecution,
                                @RequestParam StatutMarches statut, @RequestParam(required = false) String commentaire, RedirectAttributes redirectAttributes){
        try{
            marchesService.update_marche(id, code, codeBAD, typeMarche, codeZone, codeActivite, designation,ordreService, cloture,
                                                                      montant,codePresta,sourceFinancement,delaisExecution,statut, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/activites/marches";
    }

    @PostMapping("/marches/suppression")
    public String delete_marche(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            marchesService.delete_marche(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/activites/marches";
    }
}
