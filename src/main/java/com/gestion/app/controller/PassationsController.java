package com.gestion.app.controller;

import com.gestion.app.model.passations.ModesPassation;
import com.gestion.app.model.passations.PPM;
import com.gestion.app.model.passations.StatutsPassation;
import com.gestion.app.model.passations.TypesMarche;
import com.gestion.app.repository.passations.PPMRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/passations")
public class PassationsController {
    private final PPMRepository ppmRepository;

    public PassationsController(PPMRepository ppmRepository) {
        this.ppmRepository = ppmRepository;
    }

    @GetMapping("/planifications")
    public String planif(Model model){
        PPM passation = new PPM();
        PPM modif_passation = new PPM();
        List<PPM> marches = ppmRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        model.addAttribute("marches", marches);
        model.addAttribute("passation", passation);
        model.addAttribute("modif_passation", modif_passation);
        return "passations/planifications";
    }

    @PostMapping("/planifications/ajout")
    public String nouveau_planing(@ModelAttribute PPM ppm, RedirectAttributes redirectAttributes){
        try{
            ppmRepository.save(ppm);
            redirectAttributes.addFlashAttribute("successMessage", "Marché ajouté avec succès !");
            return "redirect:/passations/planifications";
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de l'ajout du marché.");
            return "redirect:/passations/planifications";
        }
    }

    @PostMapping("/planifications/modif")
    public String modif_planing(@RequestParam String reference, @RequestParam String designation,
                                @RequestParam StatutsPassation statut, @RequestParam TypesMarche typeMarche,
                                @RequestParam ModesPassation modePassation, @RequestParam Double montantEstime,
                                @RequestParam String trimestrePrevu, @RequestParam LocalDate lancementPrevu,
                                @RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            PPM ppm = new PPM();
            ppm.setId(id);
            ppm.setReference(reference);
            ppm.setDesignation(designation);
            ppm.setStatut(statut);
            ppm.setTypeMarche(typeMarche);
            ppm.setModePassation(modePassation);
            ppm.setMontantEstime(montantEstime);
            ppm.setTrimestrePrevu(trimestrePrevu);
            ppm.setLancementPrevu(lancementPrevu);
            ppmRepository.save(ppm);
            redirectAttributes.addFlashAttribute("successMessage", "Marché modifié avec succès !");
            return "redirect:/passations/planifications";
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la modification du marché.");
            return "redirect:/passations/planifications";
        }
    }

    @GetMapping("/suivis")
    public String suivis(Model model){

        return "passations/suivis";
    }
}
