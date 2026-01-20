package com.gestion.app.model.suivis;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StatutCalculator {
    public static StatutEcarts calculerStatut(LocalDate dateEcheance) {
        long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), dateEcheance);

        if (joursRestants > 15) {
            return StatutEcarts.CONFORME;
        } else if (joursRestants >= 11) {
            return StatutEcarts.A_PREPARER;
        } else if (joursRestants >= 6) {
            return StatutEcarts.SURVEILLANCE;
        } else if (joursRestants >= 0) {
            return StatutEcarts.CRITIQUE;
        } else {
            return StatutEcarts.RETARD;
        }
    }
}
