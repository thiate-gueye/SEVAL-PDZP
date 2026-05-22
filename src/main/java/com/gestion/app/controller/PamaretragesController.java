package com.gestion.app.controller;

import com.gestion.app.model.projet.*;
import com.gestion.app.service.projet.*;
import jakarta.persistence.EntityNotFoundException;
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
    @Autowired private StructureService structureService;
    @Autowired private PSEService pseService;
    @Autowired private SuivisIndicateursService suivisIndicateursService;
    @Autowired private ZonesInterventionsService zonesInterventionsService;

    @GetMapping("/composantes")
    public String composantes(Model model){
        List<Composantes> composantes = structureService.composantes();

        model.addAttribute("composantes", composantes);
        model.addAttribute("composante", new Composantes());
        model.addAttribute("sc", new SousComposantes());
        return "parametrages/composantes";
    }

    @GetMapping("/api/composantes")
    @ResponseBody
    public List<Composantes> api_composante(){
        return  structureService.composantes();
    }

    @GetMapping("/api/composantes/{id}")
    @ResponseBody
    public Composantes api_composante(@PathVariable Long id){
        return  structureService.composante( id);
    }

    @PostMapping("/composantes/ajout")
    public String add_composante(@ModelAttribute Composantes composante, RedirectAttributes redirectAttributes){
        try{
            Long id = structureService.add_composante(composante);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
            redirectAttributes.addFlashAttribute("selectedId", id);
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ composante.getCode() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
            System.out.println(e.getMessage());
        }

        return "redirect:/params/composantes";
    }

    @PostMapping("/composantes/modif")
    public String update_composantes(@ModelAttribute Composantes composante,  RedirectAttributes redirectAttributes){
        try{
            structureService.updateComposante(composante);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Le code "+ composante.getCode() +" est déjà utilisé");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée");
            System.out.println(e.getMessage());
        }
        redirectAttributes.addFlashAttribute("selectedId", composante.getId());
        return "redirect:/params/composantes";
    }

    @PostMapping("/composantes/suppression")
    public String delete_composante(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            structureService.delete_composante(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/composantes";
    }

    @PostMapping("/sous_composantes/add")
    public String add_sc(@ModelAttribute SousComposantes sc, RedirectAttributes redirectAttributes){
        try{
            structureService.add_sc(sc);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ sc.getCode() +" est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
            System.out.println(e.getMessage());
        }
        redirectAttributes.addFlashAttribute("selectedId", sc.getIdComp());
        return "redirect:/params/composantes";
    }

    @PostMapping("/sous-composantes/suppression")
    public String delete_sc(@RequestParam Long id, RedirectAttributes redirectAttributes){
        Long idComp = 0L;
        try{
            idComp = structureService.delete_sc(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        redirectAttributes.addFlashAttribute("selectedId", idComp);
        return "redirect:/params/composantes";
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
                             @RequestParam String frequence,  @RequestParam String responsable,  @RequestParam double objectifProjet,
                             RedirectAttributes redirectAttributes){
        try{
            pseService.update_pse(id, code, resultat, indicateur, description, anneeRef, valeurRef, objectifProjet, source, methode, frequence, responsable);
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
                prestataires = prestatairesService.prestatairesAcquisition(Acquisitions.PRESTATIONS_INTELLECTUELLES);

            }
            case "TRAVAUX" -> prestataires =  prestatairesService.prestatairesAcquisition(Acquisitions.TRAVAUX);
            case "FOURNITURES" ->prestataires =  prestatairesService.prestatairesAcquisition(Acquisitions.FOURNITURES);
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
    public String update_prestataire(@ModelAttribute Prestataires prestataire, RedirectAttributes redirectAttributes) {
        try {
                prestatairesService.update_prestataire(prestataire);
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
        model.addAttribute("suiviIndicateur", suiviIndicateur);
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
