package org.example.eventpro.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@lombok.RequiredArgsConstructor
public class AuthController {
    private final org.example.eventpro.repository.UtilisateurRepository users;
    public record Identity(String username, List<String> authorities, Long businessId) {}
    @GetMapping("/me")
    public Identity me(Authentication authentication) {
        return new Identity(authentication.getName(),
                authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList(),
                users.findByEmail(org.example.eventpro.security.ResourceAccess.demoEmail(authentication.getName()))
                    .map(org.example.eventpro.entity.Utilisateur::getId).orElse(null));
    }
}
