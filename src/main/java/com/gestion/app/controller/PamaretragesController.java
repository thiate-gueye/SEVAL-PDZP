package com.gestion.app.controller;

import com.gestion.app.model.passations.Fournisseurs;
import com.gestion.app.model.passations.PPM;
import com.gestion.app.repository.pamaretrages.FournisseursRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/params")
public class PamaretragesController {

    private final FournisseursRepository fournisseursRepository;

    public PamaretragesController(FournisseursRepository fournisseursRepository) {
        this.fournisseursRepository = fournisseursRepository;
    }

    @GetMapping("/fournisseurs")
    public String accueil(Model model){
        Fournisseurs fournisseur = new Fournisseurs();
        List<Fournisseurs> fournisseurs = fournisseursRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        model.addAttribute("fournisseurs", fournisseurs);
        model.addAttribute("new_fournisseur", fournisseur);

        return "parametrages/fournisseurs";
    }

    @PostMapping("/fournisseurs/ajout")
    public String nouveau_planing(@ModelAttribute Fournisseurs fournisseurs, RedirectAttributes redirectAttributes){
        try{
            fournisseursRepository.save(fournisseurs);
            redirectAttributes.addFlashAttribute("successMessage", "Fournisseur ajouté avec succès !");
            return "redirect:/params/fournisseurs";
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de l'ajout du fournisseur.");
            return "redirect:/params/fournisseurs";
        }
    }
}
