package com.gestion.app.service.projet;

import com.gestion.app.model.projet.Composantes;
import com.gestion.app.model.projet.Objectifs;
import com.gestion.app.model.projet.SousComposantes;
import com.gestion.app.repository.projet.ComposantesRepo;
import com.gestion.app.repository.projet.ObjectifsRepo;
import com.gestion.app.repository.projet.SousComposantesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class StructureService {

    @Autowired private ComposantesRepo composantesRepo;
    @Autowired private SousComposantesRepo sousComposantesRepo;
    @Autowired private ObjectifsRepo objectifsRepo;

    public List<Composantes> composantes() {
        return composantesRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    public List<SousComposantes> sous_composantes() {
        return sousComposantesRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    public List<Objectifs> objectifs() {
        return objectifsRepo.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }
}
