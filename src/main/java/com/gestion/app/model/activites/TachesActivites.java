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

    public static List<TachesActivites> atelier() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01", TypeActivites.ATELIER, false, "Elaboration et validation des TDR", 20, "TDR élabore et validé"));
        liste.add(new TachesActivites("02",TypeActivites.ATELIER, true, "Tenue de l'atelier", 80, "Atelier réalisé"));
        return liste;
    }

    public static List<TachesActivites> fourniture() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.FOURNITURE, false, "Elaboration et validation des specifications techniques", 10, "Specification élabore et validé"));
        liste.add(new TachesActivites("02",TypeActivites.FOURNITURE, false,  "Selection d'un fournisseur", 20, "Contrat signe"));
        liste.add(new TachesActivites("03",TypeActivites.FOURNITURE, true, "Reception provisoire des matériels", 60, "Matériels provisoirement réceptionné"));
        liste.add(new TachesActivites("03",TypeActivites.FOURNITURE, true, "Reception définitive des matériels", 10, "Matériels définitivement réceptionné"));
        return liste;
    }

    public static List<TachesActivites> formation() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.FORMATION, false, "Elaboration  et validation des TDR", 10, "TDR élabore et validé"));
        liste.add(new TachesActivites("02",TypeActivites.FORMATION, false, "Selection d'un consultant", 20, "Contrat signé"));
        liste.add(new TachesActivites("03",TypeActivites.FORMATION, true,"Tenue de la formation", 60, "Formation réalisé"));
        liste.add(new TachesActivites("04",TypeActivites.FORMATION, false,  "Reception du rapport de formation", 10, "Rapport réceptionné"));
        return liste;
    }

    public static List<TachesActivites> travaux() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.TRAVAUX, false,"Elaboration et validation du dossier de marché", 10, "Dossier de marché élabore et validé"));
        liste.add(new TachesActivites("02",TypeActivites.TRAVAUX, false,"Selection de l'entreprise", 25, "Contrat signe"));
        liste.add(new TachesActivites("03",TypeActivites.TRAVAUX, true,"Réalisation des travaux", 50, "Travaux réalisé"));
        liste.add(new TachesActivites("04",TypeActivites.TRAVAUX, false,"Reception provisoire des travaux", 10, "Travaux provisoirement réceptionné"));
        liste.add(new TachesActivites("05",TypeActivites.TRAVAUX, false,"Reception définitive des travaux", 5, "Travaux définitivement réceptionné"));
        return liste;
    }

    public static List<TachesActivites> etude() {
        List<TachesActivites> liste = new ArrayList<>();
        liste.add(new TachesActivites("01",TypeActivites.ETUDE, false,"Elaboration et validation des TDR", 10, "TDR élabore et validé"));
        liste.add(new TachesActivites("02",TypeActivites.ETUDE, false,"Selection d'un consultant", 20, "Contrat signé"));
        liste.add(new TachesActivites("03",TypeActivites.ETUDE, true, "Réalisation de l'étude", 60, "Etude realise"));
        liste.add(new TachesActivites("04",TypeActivites.ETUDE, false,"Validation de l'étude", 10, "Etude valide"));
        return liste;
    }
}
