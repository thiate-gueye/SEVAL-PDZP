package com.gestion.app.service.projet;

import com.gestion.app.model.projet.ZonesInterventions;
import com.gestion.app.repository.projet.ZonesInterventionsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZonesInterventionsService {
    @Autowired private ZonesInterventionsRepo zonesInterventionsRepo;

    public List<ZonesInterventions> zones(){
        return zonesInterventionsRepo.findAll(
                Sort.by(Sort.Direction.ASC, "region")
                        .and(Sort.by(Sort.Direction.ASC, "departement"))
                        .and(Sort.by(Sort.Direction.ASC, "arrondissement"))
                        .and(Sort.by(Sort.Direction.ASC, "commune"))
        );
    }

}
