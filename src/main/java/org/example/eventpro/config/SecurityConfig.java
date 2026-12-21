package org.example.eventpro.config;

import org.example.eventpro.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import jakarta.servlet.DispatcherType;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, RestAuthenticationEntryPoint entry,
                                            RestAccessDeniedHandler denied) throws Exception {
        return http
            // POC API locale pour cURL/Postman, sans cookie ni session.
            // Un navigateur peut renvoyer les identifiants Basic : réactiver CSRF avant un usage navigateur réel.
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .requestCache(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .httpBasic(basic -> basic.authenticationEntryPoint(entry))
            .exceptionHandling(errors -> errors.authenticationEntryPoint(entry).accessDeniedHandler(denied))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/events/**", "/api/evenements/**",
                    "/api/categories-billets-evenements/**").permitAll()
                .requestMatchers("/api/v1/admin/**", "/api/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
                .requestMatchers("/api/v1/events/**", "/api/evenements/**", "/api/categories-billets-evenements/**",
                    "/api/promotions/**").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/v1/reservations", "/api/reservations",
                    "/api/v1/payments/**", "/api/paiements/**").hasRole("CLIENT")
                .requestMatchers("/api/v1/reservations/**", "/api/reservations/**",
                    "/api/v1/payments/**", "/api/paiements/**", "/api/v1/refunds/**").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers("/api/v1/check-in", "/api/billets/*/controler",
                    "/api/billets/*/verifier").hasAnyRole("AGENT_CONTROLE", "ADMIN")
                .requestMatchers("/api/billets/**").hasAnyRole("CLIENT", "ADMIN")
                .anyRequest().authenticated())
            .build();
    }

    @Bean
    InMemoryUserDetailsManager users(PasswordEncoder encoder, Environment env) {
        var users = new InMemoryUserDetailsManager();
        if (env.matchesProfiles("dev")) {
            for (String key : List.of("admin", "organisateur", "agent", "client")) {
                String prefix = "eventpro.demo." + key + ".";
                users.createUser(User.withUsername(env.getRequiredProperty(prefix + "username"))
                    .password(encoder.encode(env.getRequiredProperty(prefix + "password")))
                    .roles(env.getRequiredProperty(prefix + "role")).build());
            }
        }
        return users;
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("WWW-Authenticate", "Location"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
