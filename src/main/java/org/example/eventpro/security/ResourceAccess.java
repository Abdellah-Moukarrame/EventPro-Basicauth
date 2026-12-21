package org.example.eventpro.security;

import lombok.RequiredArgsConstructor;
import org.example.eventpro.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResourceAccess {
    private final UtilisateurRepository users;
    private final ReservationRepository reservations;
    private final PaiementRepository payments;
    private final BilletRepository tickets;
    private final EvenementRepository events;
    private final CategorieBilletEvenementRepository categories;
    private final PromotionRepository promotions;

    public void actor(Long id) {
        if (hasRole("ADMIN")) return;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        boolean own = auth != null && users.findByEmail(demoEmail(auth.getName()))
                .map(user -> Objects.equals(user.getId(), id)).orElse(false);
        if (!own) throw new AccessDeniedException("Accès refusé.");
    }

    public void reservation(Long id) {
        if (!hasRole("ADMIN")) actor(reservations.findById(id).map(r -> r.getClient().getId()).orElse(null));
    }

    public void reservationReference(String reference) {
        if (!hasRole("ADMIN")) actor(reservations.findByReference(reference).map(r -> r.getClient().getId()).orElse(null));
    }

    public void payment(Long id) {
        if (!hasRole("ADMIN")) actor(payments.findById(id).map(p -> p.getReservation().getClient().getId()).orElse(null));
    }

    public void ticket(Long id) {
        if (!hasRole("ADMIN")) actor(tickets.findById(id).map(t -> t.getLigneReservation().getReservation().getClient().getId()).orElse(null));
    }

    public void ticketCode(String code) {
        if (!hasRole("ADMIN")) actor(tickets.findByCode(code).map(t -> t.getLigneReservation().getReservation().getClient().getId()).orElse(null));
    }

    public void event(Long id) {
        if (id == null) throw new AccessDeniedException("Accès refusé.");
        if (!hasRole("ADMIN")) actor(events.findById(id).map(e -> e.getOrganisateur().getId()).orElse(null));
    }

    public void category(Long id) {
        if (!hasRole("ADMIN")) event(categories.findEvenementId(id).orElse(null));
    }

    public void promotion(Long id) {
        if (!hasRole("ADMIN")) event(promotions.findById(id).map(p -> p.getEvenement().getId()).orElse(null));
    }

    private boolean hasRole(String role) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    public static String demoEmail(String username) {
        return username.toLowerCase(java.util.Locale.ROOT) + "@eventpro.test";
    }
}
