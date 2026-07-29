package com.gestion.app.repository.planifications;

import com.gestion.app.model.planifications.Associations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssociationsRepo extends JpaRepository<Associations, Long> {
}
