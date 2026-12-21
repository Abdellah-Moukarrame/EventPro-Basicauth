package org.example.eventpro.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.example.eventpro.service.RefundService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
public class RefundController {
    private final RefundService service;
    public record RefundRequest(@NotNull @Positive Long paiementId, @NotBlank @Size(max = 255) String motif) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RefundService.RefundResult request(@Valid @RequestBody RefundRequest request) {
        return service.request(request.paiementId(), request.motif());
    }
}
