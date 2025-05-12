package com.gestion.app.controller;

import com.gestion.app.model.MarcheBase.StatutMarche;
import com.gestion.app.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final MarcheTravauxRepository marcheTravauxRepository;
    private final MarcheFournituresRepository marcheFournituresRepository;
    private final MarcheConsultanceRepository marcheConsultanceRepository;
    private final ActiviteRepository activiteRepository;
    private final ResultatRepository resultatRepository;
    private final DecaissementRepository decaissementRepository;

    public DashboardController(
            MarcheTravauxRepository marcheTravauxRepository,
            MarcheFournituresRepository marcheFournituresRepository,
            MarcheConsultanceRepository marcheConsultanceRepository,
            ActiviteRepository activiteRepository,
            ResultatRepository resultatRepository,
            DecaissementRepository decaissementRepository) {
        this.marcheTravauxRepository = marcheTravauxRepository;
        this.marcheFournituresRepository = marcheFournituresRepository;
        this.marcheConsultanceRepository = marcheConsultanceRepository;
        this.activiteRepository = activiteRepository;
        this.resultatRepository = resultatRepository;
        this.decaissementRepository = decaissementRepository;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        // Compter les marchés par statut
        long nbMarchesTravaux = marcheTravauxRepository.count();
        long nbMarchesFournitures = marcheFournituresRepository.count();
        long nbMarchesConsultance = marcheConsultanceRepository.count();
        
        long nbMarchesEnCours = 
            marcheTravauxRepository.findByStatut(StatutMarche.EN_COURS_EXECUTION).size() +
            marcheFournituresRepository.findByStatut(StatutMarche.EN_COURS_EXECUTION).size() +
            marcheConsultanceRepository.findByStatut(StatutMarche.EN_COURS_EXECUTION).size();
            
        long nbMarchesTermines = 
            marcheTravauxRepository.findByStatut(StatutMarche.TERMINE).size() +
            marcheFournituresRepository.findByStatut(StatutMarche.TERMINE).size() +
            marcheConsultanceRepository.findByStatut(StatutMarche.TERMINE).size();
        
        // Compter les activités
        long nbActivites = activiteRepository.count();
        long nbFormations = activiteRepository.countByType("Formation");
        
        // Compter les résultats
        long nbResultats = resultatRepository.count();
        
        // Compter les décaissements
        long nbDecaissements = decaissementRepository.count();
        
        // Ajouter les données au modèle
        model.addAttribute("nbMarchesTravaux", nbMarchesTravaux);
        model.addAttribute("nbMarchesFournitures", nbMarchesFournitures);
        model.addAttribute("nbMarchesConsultance", nbMarchesConsultance);
        model.addAttribute("nbMarchesEnCours", nbMarchesEnCours);
        model.addAttribute("nbMarchesTermines", nbMarchesTermines);
        model.addAttribute("nbActivites", nbActivites);
        model.addAttribute("nbFormations", nbFormations);
        model.addAttribute("nbResultats", nbResultats);
        model.addAttribute("nbDecaissements", nbDecaissements);
        
        // Récupérer les marchés récents
        model.addAttribute("marchesTravaux", marcheTravauxRepository.findAll());
        model.addAttribute("activitesRecentes", activiteRepository.findAll());
        
        return "dashboard";
    }
}