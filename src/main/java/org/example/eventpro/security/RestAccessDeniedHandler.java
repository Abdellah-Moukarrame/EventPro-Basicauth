package org.example.eventpro.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public record RestAccessDeniedHandler(ObjectMapper mapper) implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        RestAuthenticationEntryPoint.write(mapper, request, response, HttpStatus.FORBIDDEN, "Accès refusé.");
    }
}
