package org.example.eventpro.repository;

import org.example.eventpro.entity.Remboursement;
import org.example.eventpro.enums.StatutRemboursement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemboursementRepository extends JpaRepository<Remboursement, Long> {
    boolean existsByPaiementIdAndStatutNot(Long paiementId, StatutRemboursement statut);
}
