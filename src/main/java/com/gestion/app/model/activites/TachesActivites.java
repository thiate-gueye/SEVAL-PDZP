package com.gestion.app.model.activites;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TachesActivites {
    private String code;
    private TypeActivites type;
    private boolean suivi;
    private String tache;
    private int taux;
    //critère de succès
    private String resultat;
    private String responsable="";

    public static List<TachesActivites> atelier() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01", TypeActivites.ATELIER, false, "Elaborer et valider les TDR", 20, "TDR élaborés et validés", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.ATELIER, true, "Réaliser l'atelier", 80, "Atelier réalisé", "FACILITATEUR"));
        return liste;
    }

    public static List<TachesActivites> fourniture() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.FOURNITURE, false, "Elaborer et valider les spécifications techniques", 10, "Spécifications techniques élaborées et validées", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.FOURNITURE, false,  "Sélectionner un fournisseur", 20, "Contrat signé", "SPM"));
        liste.add(new TachesActivites("03",TypeActivites.FOURNITURE, true, "Réceptionner provisoirement les matériaux", 60, "Matériaux provisoirement réceptionnés", "FOURNISSEUR"));
        liste.add(new TachesActivites("04",TypeActivites.FOURNITURE, false, "Réceptionner définitivement les matériaux", 10, "Matériaux définitivement réceptionnés","UGP"));
        return liste;
    }

    public static List<TachesActivites> formation() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.FORMATION, false, "Elaborer et valider des TDR", 10, "TDR élaborés et validés", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.FORMATION, false, "Sélectionner un formateur", 20, "Contrat signé", "SPM"));
        liste.add(new TachesActivites("03",TypeActivites.FORMATION, true,"Réaliser la formation", 60, "Formation réalisée", "FORMATEUR"));
        liste.add(new TachesActivites("04",TypeActivites.FORMATION, false,  "Réceptionner le rapport de la formation", 10, "Rapport réceptionné", "UGP"));
        return liste;
    }

    public static List<TachesActivites> travaux() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.TRAVAUX, false,"Elaborer et valider le dossier de marché", 10, "Dossier de marché élaboré et validé", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.TRAVAUX, false,"Sélectionner une entreprise", 25, "Contrat signé", "SPM"));
        liste.add(new TachesActivites("03",TypeActivites.TRAVAUX, true,"Réaliser les travaux", 50, "Travaux réalisés", "ENTREPRISE"));
        liste.add(new TachesActivites("04",TypeActivites.TRAVAUX, false,"Réceptionner provisoirement les travaux", 10, "Travaux provisoirement réceptionnés", "UGP"));
        liste.add(new TachesActivites("05",TypeActivites.TRAVAUX, false,"Réceptionner définitivement les travaux", 5, "Travaux définitivement réceptionnés", "UGP"));
        return liste;
    }

    // CONTRAT FORFAITAIRE

    public static List<TachesActivites> etude() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.ETUDE, false,"Elaborer et valider les TDR", 10, "TDR élaborés et validés", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.ETUDE, false,"Sélectionner un consultant", 20, "Contrat signé", "SPM"));
        liste.add(new TachesActivites("03",TypeActivites.ETUDE, true, "Réaliser l'étude", 60, "Etude réalisée", "CONSULTANT"));
        liste.add(new TachesActivites("04",TypeActivites.ETUDE, false,"Valider l'étude", 10, "Etude validée","UGP"));
        return liste;
    }

    // CONTRAT TEMPS PASSE
    public static List<TachesActivites> supervision() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.ETUDE, false,"Elaborer et valider les TDR", 10, "TDR élaborés et validés", "COORDONNATEUR"));
        liste.add(new TachesActivites("02",TypeActivites.ETUDE, false,"Sélectionner un consultant", 20, "Contrat signé", "SPM"));
        liste.add(new TachesActivites("03",TypeActivites.ETUDE, true, "Réaliser l'étude", 60, "Etude réalisée", "CONSULTANT"));
        liste.add(new TachesActivites("04",TypeActivites.ETUDE, false,"Valider l'étude", 10, "Etude validée","UGP"));
        return liste;
    }
}
