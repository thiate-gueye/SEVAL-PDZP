package com.gestion.app.controller;

import com.gestion.app.model.MarcheTravaux;
import com.gestion.app.repository.MarcheTravauxRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;

import java.util.List;

@Controller
@RequestMapping("/planifications/marches/travaux")
public class MarcheTravauxController {

    private final MarcheTravauxRepository marcheTravauxRepository;

    public MarcheTravauxController(MarcheTravauxRepository marcheTravauxRepository) {
        this.marcheTravauxRepository = marcheTravauxRepository;
    }

    @GetMapping
    public String listMarches(Model model) {
        List<MarcheTravaux> marches = marcheTravauxRepository.findAll(
                Sort.by(Sort.Direction.DESC, "dateCreation")
        );
        model.addAttribute("marches", marches);
        return "marches/travaux/list";
    }
}