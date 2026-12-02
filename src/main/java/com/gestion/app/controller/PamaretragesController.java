package com.gestion.app.controller;

import com.gestion.app.dto.SuiviIndicateurDTO;
import com.gestion.app.model.projet.*;
import com.gestion.app.service.projet.*;
import com.gestion.app.exception.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @Autowired private SecteursServices secteursServices;
    @Autowired private ResultatsServices resultatsServices;
    @Autowired private IndicateursService indicateursService;
    @Autowired private SuivisIndicateursService suivisIndicateursService;
    @Autowired private ZonesInterventionsService zonesInterventionsService;
    @Autowired private SuiviIndicateursAutoService suiviIndicateursAutoService;

    @GetMapping("/composantes")
    @PreAuthorize("hasAuthority('COMPOSANTES_CONSULTER')")
    public String composantes(Model model){
        List<Composantes> composantes = structureService.composantes();

        model.addAttribute("composantes", composantes);
        model.addAttribute("composante", new Composantes());
        model.addAttribute("sc", new SousComposantes());
        return "parametrages/composantes";
    }

    @ResponseBody
    @GetMapping("/api/composantes")
    @PreAuthorize("hasAuthority('COMPOSANTES_CONSULTER')")
    public List<Composantes> api_composante(){
        return  structureService.composantes();
    }

    @ResponseBody
    @GetMapping("/api/composantes/{id}")
    @PreAuthorize("hasAuthority('COMPOSANTES_CONSULTER')")
    public Composantes api_composante(@PathVariable Long id){
        return  structureService.composante( id);
    }

    @PostMapping("/composantes/ajout")
    @PreAuthorize("hasAuthority('COMPOSANTES_AJOUTER')")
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
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }

        return "redirect:/params/composantes";
    }

    @PostMapping("/composantes/modif")
    @PreAuthorize("hasAuthority('COMPOSANTES_MODIFIER')")
    public String update_composantes(@ModelAttribute Composantes composante,  RedirectAttributes redirectAttributes){
        try{
            structureService.updateComposante(composante);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Le code "+ composante.getCode() +" est déjà utilisé");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée");
        }
        redirectAttributes.addFlashAttribute("selectedId", composante.getId());
        return "redirect:/params/composantes";
    }

    @PostMapping("/composantes/suppression")
    @PreAuthorize("hasAuthority('COMPOSANTES_SUPPRIMER')")
    public String delete_composante(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            structureService.delete_composante(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/composantes";
    }

    @PostMapping("/sous_composantes/add")
    @PreAuthorize("hasAuthority('COMPOSANTES_AJOUTER')")
    public String add_sc(@ModelAttribute SousComposantes sc, RedirectAttributes redirectAttributes){
        try{
            structureService.add_sc(sc);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ sc.getCode() +" est déjà utilisé.");
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        redirectAttributes.addFlashAttribute("selectedId", sc.getIdComp());
        return "redirect:/params/composantes";
    }

    @PostMapping("/sous-composantes/suppression")
    @PreAuthorize("hasAuthority('COMPOSANTES_SUPPRIMER')")
    public String delete_sc(@RequestParam Long id, RedirectAttributes redirectAttributes){
        Long idComp = 0L;
        try{
            idComp = structureService.delete_sc(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        redirectAttributes.addFlashAttribute("selectedId", idComp);
        return "redirect:/params/composantes";
    }

    @GetMapping("/secteurs")
    @PreAuthorize("hasAuthority('SECTEURS_CONSULTER')")
    public String secteurs(Model model){
        Secteurs secteur = new Secteurs();
        List<Secteurs> secteurs = secteursServices.secteurs();
        model.addAttribute("secteur", secteur);
        model.addAttribute("secteurs", secteurs);
        return "parametrages/secteurs";
    }

    @PostMapping("/secteurs/ajout")
    @PreAuthorize("hasAuthority('SECTEURS_AJOUTER')")
    public String add_secteurs(@ModelAttribute Secteurs secteur, RedirectAttributes redirectAttributes){
        try{
            secteursServices.add_secteur(secteur);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Sigle "+ secteur.getSigle() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/params/secteurs";
    }

    @PostMapping("/secteurs/modif")
    @PreAuthorize("hasAuthority('SECTEURS_MODIFIER')")
    public String update_secteurs(@ModelAttribute Secteurs secteur, RedirectAttributes redirectAttributes){
        try{
            secteursServices.add_secteur(secteur);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Sigle "+ secteur.getSigle() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/params/secteurs";
    }

    @PostMapping("/secteurs/suppression")
    @PreAuthorize("hasAuthority('SECTEURS_SUPPRIMER')")
    public String delete_secteurs(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            secteursServices.delete_secteur(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/secteurs";
    }

    @GetMapping("/resultats")
    public String resultats(Model model){
        Resultats resultat = new Resultats();
        List<Resultats> resultats = resultatsServices.resultats();
        model.addAttribute("resultat", resultat);
        model.addAttribute("resultats", resultats);
        return "parametrages/resultats";
    }

    @PostMapping("/resultats/ajout")
    public String add_resultat(@ModelAttribute Resultats resultat, RedirectAttributes redirectAttributes){
        try{
            resultatsServices.add_resultat(resultat);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : code "+ resultat.getCode() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/params/resultats";
    }

    @GetMapping("/indicateurs")
    @PreAuthorize("hasAuthority('INDICATEURS_CONSULTER')")
    public String indicateurs(Model model){
        Indicateurs indicateur = new Indicateurs();
        List<Indicateurs> indicateurs = indicateursService.indicateurs();
        model.addAttribute("indicateur", indicateur);
        model.addAttribute("indicateurs", indicateurs);
        return "parametrages/indicateurs";
    }

    @PostMapping("/indicateurs/ajout")
    @PreAuthorize("hasAuthority('INDICATEURS_AJOUTER')")
    public String add_indicateurs(@ModelAttribute Indicateurs indicateur, RedirectAttributes redirectAttributes){
        try{
            indicateursService.add_indicateurs(indicateur);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ indicateur.getCode() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/params/indicateurs";
    }

    @PostMapping("/indicateurs/modif")
    @PreAuthorize("hasAuthority('INDICATEURS_MODIFIER')")
    public String update_indicateurs(@ModelAttribute Indicateurs indicateur, RedirectAttributes redirectAttributes){
        try{
            indicateursService.add_indicateurs(indicateur);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Code "+ indicateur.getCode() +" est déjà utilisé.");
        }catch (EntityNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }

        return "redirect:/params/indicateurs";
    }

    @PostMapping("/indicateurs/suppression")
    @PreAuthorize("hasAuthority('INDICATEURS_SUPPRIMER')")
    public String delete_indicateurs(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            indicateursService.delete_indicateurs(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/indicateurs";
    }

    @GetMapping("/prestataires")
    @PreAuthorize("hasAuthority('PRESTATAIRES_CONSULTER')")
    public String prestataires(Model model){
        Prestataires prestataire = new Prestataires();
        List<Prestataires> prestataires = prestatairesService.prestataires();
        model.addAttribute("prestataires", prestataires);
        model.addAttribute("prestataire", prestataire);
        return "parametrages/prestataires";
    }

    @ResponseBody
    @GetMapping("/prestatairesList")
    @PreAuthorize("hasAuthority('STRATEGIES_MODIFIER')")
    public List<Prestataires> prestataires(@RequestParam String type){
        List<Prestataires> prestataires = new ArrayList<>();
        switch (type){
            case "CONSULTANCES" -> prestataires = prestatairesService.prestatairesAcquisition(Acquisitions.PRESTATIONS_INTELLECTUELLES);
            case "TRAVAUX" -> prestataires =  prestatairesService.prestatairesAcquisition(Acquisitions.TRAVAUX);
            case "FOURNITURES" ->prestataires =  prestatairesService.prestatairesAcquisition(Acquisitions.FOURNITURES);
        }
        return prestataires;
    }

    @PostMapping("/prestataires/ajout")
    @PreAuthorize("hasAuthority('PRESTATAIRES_AJOUTER')")
    public String add_prestataire(@ModelAttribute Prestataires prestataire, RedirectAttributes redirectAttributes){
        try{
            prestatairesService.add_prestataire(prestataire);
            redirectAttributes.addFlashAttribute("successMessage", "L’élément a été ajouté avec succès.");
        }catch (ConstraintViolationException | DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cette référence est déjà utilisé.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible d’ajouter l’élément.");
        }
        return "redirect:/params/prestataires";
    }

    @PostMapping("/prestataires/modif")
    @PreAuthorize("hasAuthority('PRESTATAIRES_MODIFIER')")
    public String update_prestataire(@ModelAttribute Prestataires prestataire, RedirectAttributes redirectAttributes) {
        try {
            prestatairesService.update_prestataire(prestataire);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès.");
        } catch (ConstraintViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Cette référence est déjà utilisé.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n’a pas pu être appliquée.");
        }
        return "redirect:/params/prestataires";
    }

    @PostMapping("/prestataires/suppression")
    @PreAuthorize("hasAuthority('PRESTATAIRES_SUPPRIMER')")
    public String delete_prestataire(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            prestatairesService.delete_prestataire(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/params/prestataires";
    }

    @GetMapping("/zones")
    public String zone(Model model){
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
    @PreAuthorize("hasAuthority('INDICATEURS_CONSULTER')")
    public String suivi_indicateurs(){
        return "parametrages/suivi_indicateurs";
    }

    @ResponseBody
    @GetMapping("/api/indicateurs")
    @PreAuthorize("hasAuthority('INDICATEURS_CONSULTER')")
    public List<Indicateurs> api_indicateur(){
        return  indicateursService.indicateurs();
    }

    @ResponseBody
    @PostMapping("/api/suivis/save")
    @PreAuthorize("hasAuthority('INDICATEURS_SUIVRE')")
    public ResponseEntity<?> saveSuivis(@RequestBody List<SuiviIndicateurDTO> suivis) {
        for(SuiviIndicateurDTO dto : suivis){
            Indicateurs indicateur = indicateursService.findById(dto.getIndicateurId()).orElseThrow();
            if(indicateur.getModeSuivi() == com.gestion.app.model.projet.ModeSuiviIndicateur.AUTO){
                throw new BusinessException("Cet indicateur est configuré en suivi automatique et ne peut pas être modifié manuellement.");
            }
            suiviIndicateursAutoService.verifierModifiable(dto.getIndicateurId(), dto.getAnnee(), dto.getMois());
            SuivisIndicateurs suivi =
                    indicateursService.findByIndicateurIdAndAnneeAndMois(dto.getIndicateurId(),dto.getAnnee(),dto.getMois())
                            .orElse(new SuivisIndicateurs());
            suivi.setIndicateur(indicateur);
            suivi.setAnnee(dto.getAnnee());
            suivi.setMois(dto.getMois());
            suivi.setValeur(dto.getValeur());
            suivi.setSource(SourceSuiviIndicateur.MANUEL);

            int taux = 0;
            if(indicateur.getObjectifProjet() > 0){
                taux = (dto.getValeur() * 100) / indicateur.getObjectifProjet();
                taux = Math.min(taux,100);
            }
            suivi.setTaux(taux);
            indicateursService.saveSuivi(suivi);
        }
        return ResponseEntity.ok("OK");
    }
}