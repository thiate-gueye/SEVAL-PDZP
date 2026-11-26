package com.gestion.app.service.projet;

import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ZonesInterventionsService {
    @Autowired private ZonesInterventionsRepo zonesInterventionsRepo;
    @PersistenceContext private EntityManager entityManager;

    public List<ZonesInterventions> zones(){
        return zonesInterventionsRepo.findAll(
                Sort.by(Sort.Direction.ASC, "region")
                        .and(Sort.by(Sort.Direction.ASC, "departement"))
                        .and(Sort.by(Sort.Direction.ASC, "arrondissement"))
                        .and(Sort.by(Sort.Direction.ASC, "commune"))
        );
    }

    public List<String> getRegions(){
        List<ZonesInterventions> zonesInterventions =  zonesInterventionsRepo.findAll();
        return zonesInterventions.stream()
                .map(ZonesInterventions::getRegion)
                .distinct().sorted().toList();
    }

    public List<ZonesInterventions> zonesTrie(){
        return zonesInterventionsRepo.findAll(Sort.by(Sort.Direction.ASC, "commune"));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_zone(Long id, String region, String departement, String arrondissement, String commune, Double nbreLocalite, Double nbreMenage, Double nbreHomme, Double nbreFemme, Double nbreJeune) {
        ZonesInterventions zone = new ZonesInterventions();
        zone.setId(id);
        zone.setRegion(region.toUpperCase());
        zone.setDepartement(departement.toUpperCase());
        zone.setCommune(commune.toUpperCase());
        zone.setNbreLocalite(nbreLocalite);
        zone.setNbreMenage(nbreMenage);
        zone.setNbreHomme(nbreHomme);
        zone.setNbreFemme(nbreFemme);
        zone.setNbreJeune(nbreJeune);
        zonesInterventionsRepo.save(zone);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_zone(Long id){
        zonesInterventionsRepo.deleteById(id);
        entityManager.flush();
    }

}
