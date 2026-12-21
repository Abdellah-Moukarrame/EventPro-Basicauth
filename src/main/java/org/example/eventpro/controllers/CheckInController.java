package org.example.eventpro.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.example.eventpro.dto.response.BilletResponseDTO;
import org.example.eventpro.service.BilletService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/check-in")
@RequiredArgsConstructor
public class CheckInController {
    private final BilletService tickets;
    public record CheckInRequest(@NotBlank String code, @NotNull @Positive Long evenementId) {}

    @PostMapping
    public BilletResponseDTO checkIn(@RequestBody @Valid CheckInRequest request) {
        return tickets.controler(request.code(), request.evenementId());
    }
}
