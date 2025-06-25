package com.gestion.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/formations")
@Controller
public class FormationsController {

    @GetMapping("/planning")
    public String planning(Model modal){
        return "formations/planning";
    }

    @GetMapping("/execution")
    public String execution(Model modal){
        return "formations/execution";
    }

    @GetMapping("/decaissement")
    public String decaissement(Model modal){
        return "formations/decaissement";
    }
}
