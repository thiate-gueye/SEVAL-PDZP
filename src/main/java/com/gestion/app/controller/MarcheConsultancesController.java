package com.gestion.app.controller;

import com.gestion.app.model.planifications.PlanifMarchesConsultances;
import com.gestion.app.repository.planifications.PlanifMarchesConsultancesRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/marches/consultances")
public class MarcheConsultancesController {

    private final PlanifMarchesConsultancesRepository pmcRepository;

    public MarcheConsultancesController(PlanifMarchesConsultancesRepository pmcRepository) {
        this.pmcRepository = pmcRepository;
    }

    @GetMapping("/planning")
    public String planning(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        List<PlanifMarchesConsultances> marches = pmcRepository.findAll(
                Sort.by(Sort.Direction.DESC, "demarrage")
        );
        model.addAttribute("marches", marches);
        model.addAttribute("marcheConsultance", marcheConsultance);
        return "marches/consultances/planning";
    }

    @PostMapping("/planning/ajout")
    public String new_planing(@ModelAttribute PlanifMarchesConsultances marcheConsultance){
        pmcRepository.save(marcheConsultance);
        return "redirect:/marches/consultances/planifications";
    }

    @GetMapping("/execution")
    public String execution(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        List<PlanifMarchesConsultances> marches = pmcRepository.findAll(
                Sort.by(Sort.Direction.DESC, "demarrage")
        );
        model.addAttribute("marches", marches);
        model.addAttribute("marcheConsultance", marcheConsultance);
        return "marches/consultances/execution";
    }

    @GetMapping("/decaissement")
    public String decaissement(Model model) {
        PlanifMarchesConsultances marcheConsultance = new PlanifMarchesConsultances();
        List<PlanifMarchesConsultances> marches = pmcRepository.findAll(
                Sort.by(Sort.Direction.DESC, "demarrage")
        );
        model.addAttribute("marches", marches);
        model.addAttribute("marcheConsultance", marcheConsultance);
        return "marches/consultances/decaissement";
    }


}
