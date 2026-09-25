package com.gestion.app.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {
    public List<Double> getParams(){
        List<Double> params = new ArrayList<>();
        // INDICATEURS FINANCIERS
        params.add(0, 32.57);
        params.add(1, 347.0);
        params.add(2, 30.27);
        params.add(3, 94.70);
        params.add(4, 234.0);

        // PERFORMANCE PAR COMPOSANTE
        params.add(5, 1365.0);
        params.add(6, 630.0);
        params.add(7, 680.0);
        params.add(8, 440.0);
        params.add(9, 5.0);
        params.add(10, 22.0);

        // PRODUCTION SEMENCIÈRE
        params.add(11, 36.0);
        params.add(12, 360.0);
        params.add(13, 1376.0);
        params.add(14, 2060.0);

        // ÉLEVAGE ET AMÉLIORATION GÉNÉTIQUE
        params.add(15, 370.0);
        params.add(16, 175.0);
        params.add(17, 640.0);
        params.add(18, 130.0);

        // EMPLOI ET INSERTION DES JEUNES
        params.add(19, 177.0);
        params.add(20, 58.0);
        params.add(21, 21.0);
        params.add(22, 80.0);

        // RENFORCEMENT DES CAPACITÉS
        params.add(23, 16017.0);
        params.add(24, 1000.0);
        params.add(25, 1601.7);
        params.add(26, 100.0);
        params.add(27, 52.4);
        params.add(28, 60.9);

        // PERFORMANCE ENVIRONNEMENTALE
        params.add(29, 3.0);
        params.add(30, 177.0);
        params.add(31, 21900.0);
        params.add(32, 64.0);
        params.add(33, 9468.0);
        params.add(34, 263.0);
        params.add(35, 747.0);
        params.add(36, 39.0);

        return params;
    }
}
