package org.example.eventpro.controllers;

import lombok.RequiredArgsConstructor;
import org.example.eventpro.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final EvenementRepository events;
    private final ReservationRepository reservations;
    private final PaiementRepository payments;

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        return Map.of("events", events.count(), "reservations", reservations.count(), "payments", payments.count());
    }
}
