package com.gestion.app.repository.projet;

import com.gestion.app.model.projet.CRM;
import com.gestion.app.model.projet.PSE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CRMRepo extends JpaRepository<CRM,Long> {
    CRM findByPse(PSE pse);

    @Query("SELECT c FROM CRM c WHERE c.pse.code = ?1")
    CRM findByCode(String code);
}
