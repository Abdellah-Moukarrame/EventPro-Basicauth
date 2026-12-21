package org.example.eventpro.controllers;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.example.eventpro.dto.request.EventCreateRequest;
import org.example.eventpro.dto.request.EventUpdateRequest;
import org.example.eventpro.dto.request.EvenementStatutRequest;
import org.example.eventpro.dto.response.EventResponseDTO;
import org.example.eventpro.service.EvenementService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/evenements", "/api/v1/events"})
@Tag(name = "Événements")
@RequiredArgsConstructor
public class EvenementController {

    private final EvenementService evenementService;
    private final org.example.eventpro.security.ResourceAccess access;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponseDTO create(
            @Valid @RequestBody EventCreateRequest request
    ) {
        access.actor(request.getOrganisateurId());
        return evenementService.create(request);
    }

    @GetMapping
    public List<EventResponseDTO> findAll() {
        return evenementService.findAll();
    }

    @GetMapping("/{id}")
    public EventResponseDTO findById(@PathVariable Long id) {
        return evenementService.findById(id);
    }

    @PutMapping("/{id}")
    public EventResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody EventUpdateRequest request
    ) {
        access.event(id);
        return evenementService.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    public EventResponseDTO updateStatut(@PathVariable Long id, @Valid @RequestBody EvenementStatutRequest request) {
        access.event(id);
        return evenementService.updateStatut(id, request.statut());
    }

    @PutMapping("/{id}/publish")
    public EventResponseDTO publish(@PathVariable Long id) {
        access.event(id);
        return evenementService.updateStatut(id, org.example.eventpro.enums.StatutEvenement.PUBLISHED);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        access.event(id);
        evenementService.delete(id);
    }
}
