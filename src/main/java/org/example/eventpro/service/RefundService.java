package org.example.eventpro.service;

import lombok.RequiredArgsConstructor;
import org.example.eventpro.entity.Remboursement;
import org.example.eventpro.enums.*;
import org.example.eventpro.exceptions.*;
import org.example.eventpro.repository.*;
import org.example.eventpro.security.ResourceAccess;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Clock;

@Service
@RequiredArgsConstructor
public class RefundService {
    private final PaiementRepository payments;
    private final RemboursementRepository refunds;
    private final ResourceAccess access;
    private final Clock clock;
    public record RefundResult(long id, long paiementId, BigDecimal montant, StatutRemboursement statut) {}

    @Transactional
    public RefundResult request(Long paymentId, String reason) {
        access.payment(paymentId);
        var payment = payments.findWithLockById(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable."));
        if (payment.getStatut() != StatutPaiement.SUCCESS) throw new BusinessException("Paiement non confirmé.");
        if (refunds.existsByPaiementIdAndStatutNot(paymentId, StatutRemboursement.REJECTED))
            throw new BusinessException("Une demande existe déjà pour ce paiement.");
        var refund = refunds.save(Remboursement.demander(payment, reason.strip(), clock.instant()));
        return new RefundResult(refund.getId(), paymentId, refund.getMontant(), refund.getStatut());
    }
}
