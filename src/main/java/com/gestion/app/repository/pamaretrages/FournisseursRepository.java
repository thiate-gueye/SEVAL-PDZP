package com.gestion.app.repository.pamaretrages;

import com.gestion.app.model.passations.Fournisseurs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FournisseursRepository extends JpaRepository<Fournisseurs, Long> {

    Fournisseurs findFournisseurById(Long id);
}
