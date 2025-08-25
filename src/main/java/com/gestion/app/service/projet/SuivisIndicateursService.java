package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Indicateurs;
import com.gestion.app.model.projet.SuivisIndicateurs;
import com.gestion.app.repository.projet.IndicateursRepo;
import com.gestion.app.repository.projet.SuivisIndicateursRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
public class SuivisIndicateursService {
    @Autowired private SuivisIndicateursRepo suivisIndicateursRepo;
    @Autowired private IndicateursRepo indicateursRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<SuivisIndicateurs> suivisIndicateurs(){
        return suivisIndicateursRepo.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void add_suivi(SuivisIndicateurs suiviIndicateur) {
        Indicateurs indicateur = indicateursRepo.findByCode(suiviIndicateur.getCodeInd());
        if (indicateur == null) {
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + suiviIndicateur.getCodeInd());
        }
        LocalDate currentDate = LocalDate.now();
        String code = "S_"+suiviIndicateur.getCodeInd()+"_"+currentDate.getMonthValue()+"_"+currentDate.getYear();
        suiviIndicateur.setCode(code);
        suiviIndicateur.setIndicateur(indicateur);
        suiviIndicateur.setDateSuivi(currentDate);
        suiviIndicateur.setAnnee(currentDate.getYear());
        suiviIndicateur.setMois(currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase());
        suivisIndicateursRepo.save(suiviIndicateur);
        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_suivi(Long id, String codeInd, double valeur, String commentaire) {
        SuivisIndicateurs suiviIndicateur = suivisIndicateursRepo.getReferenceById(id);
        Indicateurs indicateur = indicateursRepo.findByCode(codeInd);
        if (indicateur == null) {
            throw new EntityNotFoundException("Aucun indicateur trouvé avec le code : " + codeInd);
        }
        suiviIndicateur.setIndicateur(indicateur);
        LocalDate currentDate = LocalDate.now();
        String code = "S_"+codeInd+"_"+currentDate.getMonthValue()+"_"+currentDate.getYear();
        suiviIndicateur.setCode(code);
        suiviIndicateur.setValeur(valeur);
        suiviIndicateur.setCommentaire(commentaire);
        suivisIndicateursRepo.save(suiviIndicateur);
        entityManager.flush();
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_suivi(Long id){
        suivisIndicateursRepo.deleteById(id);
        entityManager.flush();
    }
}
