package org.example.eventpro;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:basic-security-tests;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class BasicSecurityTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    static final String V1 = "/api/v1";

    @Test
    void publicAndChallengeAndIdentity() throws Exception {
        mvc.perform(get(V1 + "/events")).andExpect(status().isOk());
        String missing = mvc.perform(get(V1 + "/auth/me")).andExpect(status().isUnauthorized())
            .andExpect(header().string("WWW-Authenticate", "Basic realm=\"EventPro\""))
            .andExpect(jsonPath("$.error").value("Unauthorized"))
            .andExpect(jsonPath("$.path").value(V1 + "/auth/me"))
            .andExpect(jsonPath("$.timestamp").exists()).andReturn().getResponse().getContentAsString();
        for (String user : new String[]{"client", "inconnu"}) {
            String invalid = mvc.perform(get(V1 + "/auth/me").with(httpBasic(user, "invalid")))
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
            assertThat(json.readTree(invalid).get("message")).isEqualTo(json.readTree(missing).get("message"));
        }
        var result = mvc.perform(get(V1 + "/auth/me").with(httpBasic("client", "Client@123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("client"))
            .andExpect(jsonPath("$.authorities[0]").value("ROLE_CLIENT"))
            .andExpect(header().doesNotExist("Set-Cookie")).andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
        mvc.perform(get(V1 + "/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void eventCreationAndPublication() throws Exception {
        long orga = read(mvc.perform(get(V1 + "/auth/me").with(httpBasic("organisateur", "Orga@123")))
            .andExpect(status().isOk()).andReturn()).get("businessId").asLong();
        Instant now = Instant.now();
        String body = """
            {"titre":"Test sécurité","lieu":"YouCode","capacite":40,"organisateurId":%d,
            "dateOuvertureVente":"%s","dateClotureVente":"%s","dateDebut":"%s","dateFin":"%s"}
            """.formatted(orga, now.minusSeconds(60), now.plusSeconds(1800),
                    now.plusSeconds(3600), now.plusSeconds(7200));
        mvc.perform(post(V1 + "/events").with(httpBasic("client", "Client@123")).contentType(APPLICATION_JSON).content(body))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.message").value("Accès refusé."));
        long id = read(mvc.perform(post(V1 + "/events").with(httpBasic("organisateur", "Orga@123"))
            .contentType(APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        mvc.perform(put(V1 + "/events/{id}/publish", id).with(httpBasic("organisateur", "Orga@123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("PUBLISHED"));
    }

    @Test
    void realReservationPaymentCheckInAndRefund() throws Exception {
        long client = read(mvc.perform(get(V1 + "/auth/me").with(httpBasic("client", "Client@123")))
            .andExpect(status().isOk()).andReturn()).get("businessId").asLong();
        var category = read(mvc.perform(get("/api/categories-billets-evenements"))
            .andExpect(status().isOk()).andReturn()).get(0);
        String body = """
            {"clientId":%d,"lignes":[{"categorieBilletEvenementId":%d,"quantite":1}]}
            """.formatted(client, category.get("id").asLong());
        mvc.perform(post(V1 + "/reservations").with(httpBasic("organisateur", "Orga@123"))
            .contentType(APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post(V1 + "/reservations").with(httpBasic("client", "Client@123"))
            .contentType(APPLICATION_JSON).content(body.replace("\"clientId\":" + client, "\"clientId\":999999")))
            .andExpect(status().isForbidden());
        long reservation = read(mvc.perform(post(V1 + "/reservations").with(httpBasic("client", "Client@123"))
            .contentType(APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        String pay = "{\"reservationId\":" + reservation + ",\"montant\":25.00}";
        mvc.perform(post(V1 + "/payments").with(httpBasic("admin", "Admin@123")).contentType(APPLICATION_JSON).content(pay))
            .andExpect(status().isForbidden());
        long payment = read(mvc.perform(post(V1 + "/payments").with(httpBasic("client", "Client@123"))
            .contentType(APPLICATION_JSON).content(pay)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        mvc.perform(get(V1 + "/payments/{id}", payment).with(httpBasic("admin", "Admin@123"))).andExpect(status().isOk());
        var ticket = read(mvc.perform(get("/api/billets/reservation/{id}", reservation).with(httpBasic("client", "Client@123")))
            .andExpect(status().isOk()).andReturn()).get(0);
        String checkIn = "{\"code\":\"" + ticket.get("code").asText() + "\",\"evenementId\":" + ticket.get("evenementId").asLong() + "}";
        mvc.perform(post(V1 + "/check-in").with(httpBasic("client", "Client@123"))
            .contentType(APPLICATION_JSON).content(checkIn)).andExpect(status().isForbidden());
        mvc.perform(post(V1 + "/check-in").with(httpBasic("agent", "Agent@123"))
            .contentType(APPLICATION_JSON).content(checkIn)).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("USED"));
        mvc.perform(post(V1 + "/refunds").with(httpBasic("client", "Client@123"))
            .contentType(APPLICATION_JSON).content("{\"paiementId\":" + payment + ",\"motif\":\"Demande de démonstration\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("PENDING"));
    }

    @Test
    void dashboardCorsAndOpenApi() throws Exception {
        mvc.perform(get(V1 + "/admin/dashboard").with(httpBasic("admin", "Admin@123"))).andExpect(status().isOk());
        mvc.perform(get(V1 + "/admin/dashboard").with(httpBasic("organisateur", "Orga@123"))).andExpect(status().isForbidden());
        mvc.perform(options(V1 + "/events").header("Origin", "http://localhost:4200")
            .header("Access-Control-Request-Method", "POST").header("Access-Control-Request-Headers", "Authorization"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
    }

    private com.fasterxml.jackson.databind.JsonNode read(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }
}
