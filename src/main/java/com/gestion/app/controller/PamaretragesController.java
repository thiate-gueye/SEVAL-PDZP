package com.gestion.app.controller;

import com.gestion.app.model.projet.*;
import com.gestion.app.repository.pamaretrages.FournisseursRepository;
import com.gestion.app.service.projet.*;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.TransactionException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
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
    @Autowired private IndicateursService indicateursService;
    @Autowired private StructureService structureService;
    @Autowired private ResultatsService resultatsService;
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

    @GetMapping("/objectifs")
    public String objectifs(Model model){
        List<Objectifs> objectifs = structureService.objectifs();
        model.addAttribute("objectifs", objectifs);

        return "parametrages/objectifs";
    }

    @GetMapping("/resultats")
    public String resultats(Model model){
        Resultats resultat = new Resultats();
        List<Resultats> resultats = resultatsService.resultats();

        model.addAttribute("resultat", resultat);
        model.addAttribute("resultats", resultats);
        model.addAttribute("objectifs", structureService.objectifs());
        model.addAttribute("sous_composantes", structureService.sous_composantes());

        return "parametrages/resultats";
    }

    @PostMapping("/resultats/ajout")
    public String add_resultat(@ModelAttribute Resultats resultat, RedirectAttributes redirectAttributes){
        try{
            resultatsService.add_resultat(resultat);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/resultats";
    }

    @PostMapping("/resultats/modif")
    public String update_resultat(@RequestParam Long id, @RequestParam String code, @RequestParam String sous_composante,
                                  @RequestParam String objectif, @RequestParam String niveau, @RequestParam String libelle,  RedirectAttributes redirectAttributes){
        try{
            resultatsService.update_resultat(id, code, sous_composante, objectif, niveau, libelle);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/resultats";
    }

    @PostMapping("/resultats/suppression")
    public String delete_resultat(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            resultatsService.delete_resultat(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }

        return "redirect:/params/resultats";
    }

    @GetMapping("/indicateurs")
    public String indicateurs(Model model){
        List<Indicateurs> indicateurs = indicateursService.indicateurs();
        Indicateurs  indicateur= new Indicateurs();

        model.addAttribute("indicateurs", indicateurs);
        model.addAttribute("indicateur", indicateur);
        model.addAttribute("resultats", resultatsService.resultats());

        return "parametrages/indicateurs";
    }

    @PostMapping("/indicateurs/ajout")
    public String add_indicateur(@ModelAttribute Indicateurs indicateur, @RequestParam double c26,
                                 @RequestParam double c28, @RequestParam double c30,  RedirectAttributes redirectAttributes){
        try {
            indicateursService.add_indicateur(indicateur, c26, c28, c30);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        }catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/indicateurs";
    }

    @PostMapping("/indicateurs/modif")
    public String update_indicateur(@RequestParam long id, @RequestParam String code, @RequestParam String libelle,
                                    @RequestParam String codeResult, @RequestParam String description, @RequestParam String source,
                                    @RequestParam String frequence, @RequestParam double c26, @RequestParam double c28,
                                    @RequestParam double c30, @RequestParam String old,  RedirectAttributes redirectAttributes) throws TransactionException{
        try {
            indicateursService.update_indicateur(id, code, libelle, codeResult, description, source, frequence, c26, c28, c30, old);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce code est déjà utilisé.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/indicateurs";
    }

    @PostMapping("/indicateurs/suppression")
    public String delete_indicateur(@RequestParam String code, RedirectAttributes redirectAttributes){
        try{
            indicateursService.delete_indicateur(code);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/indicateurs";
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
            case "CONSULTANCES" -> prestataires = prestatairesService.prestatairesConsultances();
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
    public String update_prestataire(@RequestParam  Long id, @RequestParam String reference, @RequestParam String type,
                                     @RequestParam String sigle, @RequestParam String prestataire, RedirectAttributes redirectAttributes) {
        try {
                prestatairesService.update_prestataire(id, reference, type, sigle, prestataire);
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
        List<Indicateurs> indicateurs = indicateursService.indicateurs();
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
