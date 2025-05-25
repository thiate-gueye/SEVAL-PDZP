package com.gestion.app.controller.planifications.marches;

import com.gestion.app.model.MarcheFournitures;
import com.gestion.app.repository.MarcheFournituresRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/marches/fournitures")
public class MarcheFournituresController {

    private final MarcheFournituresRepository marcheFournituresRepository;

    public MarcheFournituresController(MarcheFournituresRepository marcheFournituresRepository) {
        this.marcheFournituresRepository = marcheFournituresRepository;
    }

    @GetMapping("/planifications")
    public String listMarches(Model model) {
        List<MarcheFournitures> marches = marcheFournituresRepository.findAll(
                Sort.by(Sort.Direction.DESC, "dateCreation")
        );
        model.addAttribute("marches", marches);
        return "planifications/marches/fournitures";
    }
}
