package com.gestion.app.service.projet;

import com.gestion.app.exception.BusinessException;
import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.ModeSuiviIndicateur;
import com.gestion.app.model.projet.SourceSuiviIndicateur;
import com.gestion.app.model.projet.SuivisIndicateurs;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.SuivisIndicateursRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class SuiviIndicateursAutoService {

    private final SuivisIndicateursRepo suivisRepo;
    private final IndicateursRepo indicateursRepo;

    public SuiviIndicateursAutoService(SuivisIndicateursRepo suivisRepo, IndicateursRepo indicateursRepo) {
        this.suivisRepo = suivisRepo;
        this.indicateursRepo = indicateursRepo;
    }
    @Transactional
    public void alimenter(Long indicateurId, int annee, int mois, int realise) {
        if (realise <= 0) {
            return;
        }
        Indicateurs indicateur = indicateursRepo.findById(indicateurId)
                .orElseThrow(() -> new BusinessException("Indicateur introuvable : " + indicateurId));
        if (indicateur.getModeSuivi() == ModeSuiviIndicateur.MANUEL) {
            throw new BusinessException(
                    "Cet indicateur est configuré en suivi manuel et ne peut pas être alimenté automatiquement.");
        }

        SuivisIndicateurs suivi = suivisRepo
                .findByIndicateurIdAndAnneeAndMois(indicateurId, annee, mois)
                .orElseGet(() -> {
                    SuivisIndicateurs s = new SuivisIndicateurs();
                    s.setIndicateur(indicateur);
                    s.setAnnee(annee);
                    s.setMois(mois);
                    s.setValeur(0);
                    s.setTaux(0);
                    return s;
                });

        if (suivi.getId() != null && suivi.getSource() == SourceSuiviIndicateur.MANUEL) {
            log.info("Case {} année {} mois {} bascule de MANUEL vers AUTO",
                    indicateur.getCode(), annee, mois);
        }
        int cumulPrecedent = cumulAvantMois(indicateur.getId(), annee, mois);
        suivi.setSource(SourceSuiviIndicateur.AUTO);
        suivi.setValeur(cumulPrecedent + realise);
        suivi.setTaux(calculerTaux(indicateur, suivi.getValeur()));
        suivisRepo.save(suivi);

        propagerCumul(indicateur, annee, mois, realise);
    }

    private void propagerCumul(Indicateurs indicateur, int annee, int moisModifie, int augmentation) {
        if (augmentation <= 0) {
            return;
        }
        List<SuivisIndicateurs> suivisAnnee =
                suivisRepo.findByIndicateurIdAndAnneeOrderByMoisAsc(indicateur.getId(), annee);
        for (SuivisIndicateurs s : suivisAnnee) {
            if (s.getMois() > moisModifie && s.getSource() == SourceSuiviIndicateur.AUTO) {
                s.setValeur(s.getValeur() + augmentation);
                s.setTaux(calculerTaux(indicateur, s.getValeur()));
                suivisRepo.save(s);
            }
        }
    }

    private int cumulAvantMois(Long indicateurId, int annee, int mois) {
        if (mois <= 1) {
            return 0;
        }
        return suivisRepo.findByIndicateurIdAndAnneeOrderByMoisAsc(indicateurId, annee).stream()
                .filter(s -> s.getMois() < mois)
                .mapToInt(SuivisIndicateurs::getValeur)
                .max()
                .orElse(0);
    }

    private int calculerTaux(Indicateurs indicateur, int valeur) {
        if (indicateur.getObjectifProjet() <= 0) {
            return 0;
        }
        return Math.min((valeur * 100) / indicateur.getObjectifProjet(), 100);
    }

    public void verifierModifiable(Long indicateurId, int annee, int mois) {
        Optional<SuivisIndicateurs> suivi =
                suivisRepo.findByIndicateurIdAndAnneeAndMois(indicateurId, annee, mois);
        if (suivi.isPresent() && suivi.get().getSource() == SourceSuiviIndicateur.AUTO) {
            throw new BusinessException(
                    "Cette valeur est alimentée automatiquement par le suivi des plannings et ne peut pas être modifiée.");
        }
    }
}
