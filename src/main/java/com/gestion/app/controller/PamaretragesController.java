package com.gestion.app.controller;

import com.gestion.app.model.projet.*;
import com.gestion.app.service.projet.*;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.TransactionException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/params")
public class PamaretragesController {

    @Autowired private PrestatairesService prestatairesService;
    @Autowired private CRMService crmService;
    @Autowired private StructureService structureService;
    @Autowired private PSEService pseService;
    @Autowired private SuivisIndicateursService suivisIndicateursService;
    @Autowired private ZonesInterventionsService zonesInterventionsService;

    @GetMapping("/composantes")
    public String composantes(Model model){
        List<Composantes> composantes = structureService.composantes();
        model.addAttribute("composantes", composantes);

        return "parametrages/composantes";
    }

    @GetMapping("/sous-composantes")
    public String sous_composantes(Model model){
        List<SousComposantes> sousComposantes = structureService.sous_composantes();
        model.addAttribute("sous_composantes", sousComposantes);

        return "parametrages/sous-composantes";
    }

    @GetMapping("/pse")
    public String pses(Model model){
        PSE pse = new PSE();
        List<PSE> pses = pseService.pses();

        model.addAttribute("pse", pse);
        model.addAttribute("pses", pses);
        return "parametrages/pse";
    }

    @PostMapping("/pse/ajout")
    public String add_pse(@ModelAttribute PSE pse, RedirectAttributes redirectAttributes){
        try{
            pseService.add_pse(pse);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ pse.getCode() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/pse";
    }

    @PostMapping("/pse/modif")
    public String update_pse(@RequestParam Long id, @RequestParam String source, @RequestParam String code,
                             @RequestParam Results resultat, @RequestParam String indicateur, @RequestParam String description,
                             @RequestParam int anneeRef, @RequestParam double valeurRef, @RequestParam String methode,
                             @RequestParam String frequence,  @RequestParam String responsable,  RedirectAttributes redirectAttributes){
        try{
            pseService.update_pse(id, code, resultat, indicateur, description, anneeRef, valeurRef, source, methode, frequence, responsable);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ code +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/pse";
    }

    @PostMapping("/pse/suppression")
    public String delete_pse(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            pseService.delete_pse(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/params/pse";
    }

    @GetMapping("/cmr")
    public String cmrs(Model model){
        List<CRM> crms = crmService.crms();
        CRM  crm= new CRM();

        model.addAttribute("crms", crms);
        model.addAttribute("crm", crm);

        return "parametrages/cmr";
    }

    @PostMapping("/cmr/modif")
    public String update_crm(@RequestParam long id, @RequestParam double c26, @RequestParam double c27, @RequestParam double c28,
                             @RequestParam double c29, @RequestParam double c30, RedirectAttributes redirectAttributes){
        try {
            crmService.update_crm(id, c26, c27, c28, c29, c30);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/cmr";
    }

    @GetMapping("/prestataires")
    public String prestataires(Model model){
        Prestataires prestataire = new Prestataires();
        List<Prestataires> prestataires = prestatairesService.prestataires();
        
        model.addAttribute("prestataires", prestataires);
        model.addAttribute("prestataire", prestataire);

        return "parametrages/prestataires";
    }

    @GetMapping("/prestatairesList")
    @ResponseBody
    public List<Prestataires> prestataires(@RequestParam String type){
        List<Prestataires> prestataires = new ArrayList<>();
        switch (type){
            case "CONSULTANCES" -> {
                prestataires = prestatairesService.prestatairesConsultances(TypePrestataires.CONSULTANT_INDIVIDUEL);
                prestataires.addAll(prestatairesService.prestatairesConsultances(TypePrestataires.CABINET));
            }
            case "TRAVAUX" -> prestataires =  prestatairesService.prestatairesTravaux();
            case "FOURNITURES" ->prestataires =  prestatairesService.prestatairesFournitures();
        }
        return prestataires;
    }

    @PostMapping("/prestataires/ajout")
    public String add_prestataire(@ModelAttribute Prestataires prestataire, RedirectAttributes redirectAttributes){
        try{
            prestatairesService.add_prestataire(prestataire);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        }catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cette référence est déjà utilisé.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/prestataires";
    }

    @PostMapping("/prestataires/modif")
    public String update_prestataire(@RequestParam  Long id, @RequestParam String reference, @RequestParam TypePrestataires type,
                                     @RequestParam String sigle, @RequestParam String prestataire, @RequestParam String contact,
                                     @RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
                prestatairesService.update_prestataire(id, reference, type, sigle, prestataire, contact, email);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cette référence est déjà utilisé.");
        } catch (Exception e) {
            System.out.println(e.getClass());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/prestataires";
    }

    @PostMapping("/prestataires/suppression")
    public String delete_prestataire(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            prestatairesService.delete_prestataire(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/params/prestataires";
    }

    @GetMapping("/zones")
    public String zone(Model model){
        ZonesInterventions zone = new ZonesInterventions();
        List<ZonesInterventions> zones = zonesInterventionsService.zones();

        model.addAttribute("zone", zone);
        model.addAttribute("zones", zones);

        return "parametrages/zones";
    }

    @PostMapping("/zones/modif")
    public String update_zone(@RequestParam Long id, @RequestParam String region, @RequestParam String departement,
                              @RequestParam String arrondissement, @RequestParam String commune, @RequestParam Double nbreLocalite,
                              @RequestParam Double nbreMenage, @RequestParam Double nbreHomme, @RequestParam Double nbreFemme,
                              @RequestParam Double nbreJeune, RedirectAttributes redirectAttributes){
        try{
            zonesInterventionsService.update_zone(id, region, departement, arrondissement, commune, nbreLocalite, nbreMenage, nbreHomme, nbreFemme, nbreJeune);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cette zone existe déjà.");
        } catch (Exception e) {
            System.out.println(e.getClass());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/zones";
    }

    @PostMapping("/zones/suppression")
    public String delete_zone(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            zonesInterventionsService.delete_zone(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/params/zones";
    }

    @GetMapping("/suivi-indicateurs")
    public String suivi_indicateurs(Model model){
        SuivisIndicateurs suiviIndicateur  = new SuivisIndicateurs();
        List<SuivisIndicateurs> suivisIndicateurs = suivisIndicateursService.suivisIndicateurs();
        List<CRM> indicateurs = crmService.crms();
        model.addAttribute("suiviIndicateur", suiviIndicateur);
        model.addAttribute("indicateurs", indicateurs);
        model.addAttribute("suivisIndicateurs", suivisIndicateurs);

        return "parametrages/suivi_indicateurs";
    }

    @PostMapping("/suivi-indicateurs/ajout")
    public String add_suivi_indicateur(@ModelAttribute SuivisIndicateurs suiviIndicateur, RedirectAttributes redirectAttributes){
        try{
            suivisIndicateursService.add_suivi(suiviIndicateur);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        }catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cet indicateur fait déjà l'objet d'un suivi mensuel.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/suivi-indicateurs";
    }

    @PostMapping("/suivi-indicateurs/modif")
    public String update_suivi(@RequestParam Long id,  @RequestParam String codeInd, @RequestParam double valeur,
                               @RequestParam String commentaire, RedirectAttributes redirectAttributes){
        try{
            suivisIndicateursService.update_suivi(id, codeInd, valeur, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Le suivi de cet  indicateur  existe déjà.");
        } catch (Exception e) {
            System.out.println(e.getClass());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/suivi-indicateurs";
    }

    @PostMapping("/suivi-indicateurs/suppression")
    public String delete_suivi(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            suivisIndicateursService.delete_suivi(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/params/suivi-indicateurs";
    }

}
