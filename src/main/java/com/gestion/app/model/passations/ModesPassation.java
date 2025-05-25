package com.gestion.app.model.passations;

import lombok.Getter;

@Getter
public enum ModesPassation {
    AOO("AOO", "Appel d’Offre Ouvert"),
    AOO_2E("AOO-2E", "Appel d’Offre Ouvert en Deux Étapes"),
    AMI("AMI", "Appel Public à Manifestation d’Intérêt"),
    AOO_PQ("AOO-PQ", "Appel d’Offre Ouvert avec Pré Qualification"),
    DRPS("DRPS", "Demande de Renseignements et de Prix Simple"),
    DRPR("DRPR", "Demande de Renseignements et de Prix Restreinte"),
    DRPCO("DRC", "Demande de Renseignements et de Prix à Compétition Ouverte");

    private final String code;
    private final String libelle;

    ModesPassation(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public static ModesPassation fromCode(String code) {
        for (ModesPassation mode : values()) {
            if (mode.code.equalsIgnoreCase(code)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Code inconnu : " + code);
    }
}
