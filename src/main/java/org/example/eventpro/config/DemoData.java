package org.example.eventpro.config;

import org.example.eventpro.dto.request.*;
import org.example.eventpro.enums.StatutEvenement;
import org.example.eventpro.repository.UtilisateurRepository;
import org.example.eventpro.security.ResourceAccess;
import org.example.eventpro.service.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import java.math.BigDecimal;
import java.time.Instant;

@Configuration
@Profile("dev")
public class DemoData {
    @Bean
    ApplicationRunner demoFixtures(Environment env, UtilisateurRepository repository, UtilisateurService users,
                                   EvenementService events, CategorieBilletEvenementService categories) {
        return args -> {
            String client = ResourceAccess.demoEmail(env.getRequiredProperty("eventpro.demo.client.username"));
            String orga = ResourceAccess.demoEmail(env.getRequiredProperty("eventpro.demo.organisateur.username"));
            String businessPassword = java.util.UUID.randomUUID().toString();
            if (repository.findByEmail(client).isEmpty()) users.register(registration("Client démo", client, businessPassword));
            if (repository.findByEmail(orga).isEmpty()) users.createOrganisateur(registration("Organisateur démo", orga, businessPassword));
            if (events.findAll().stream().anyMatch(e -> e.getTitre().equals("EventPro Démo"))) return;
            var now = Instant.now();
            var event = new EventCreateRequest();
            event.setTitre("EventPro Démo");
            event.setLieu("Youssoufia");
            event.setCapacite(100);
            event.setDateOuvertureVente(now.minusSeconds(3600));
            event.setDateClotureVente(now.plusSeconds(86400 * 6L));
            event.setDateDebut(now.plusSeconds(86400 * 7L));
            event.setDateFin(now.plusSeconds(86400 * 8L));
            event.setOrganisateurId(repository.findByEmail(orga).orElseThrow().getId());
            var created = events.create(event);
            categories.create(new CategorieEvenementCreateRequest(created.getId(), "Standard", new BigDecimal("25.00"), 100, 100));
            events.updateStatut(created.getId(), StatutEvenement.PUBLISHED);
        };
    }
    private RegisterRequest registration(String name, String email, String password) {
        var result = new RegisterRequest();
        result.setNom(name); result.setEmail(email); result.setMotDePasse(password);
        return result;
    }
}
