package com.pulselink.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;

import java.time.Instant;

/**
 * Security for the REST API (/api/**), checked before the website rules.
 *
 * The API is stateless: every call sends HTTP Basic credentials and no
 * session cookie is created or read. Because the browser's login cookie is
 * never accepted here, a forged cross-site request cannot act as a logged-in
 * user, so CSRF tokens are not needed for this chain (the Vaadin UI keeps
 * its own CSRF protection).
 *
 * Public:  POST /api/donors (self-registration), GET /api/donors/search
 * Admin:   DELETE /api/donors/{id}
 * Logged in (admin or the donor who owns the record): everything else;
 * ownership is checked in DonorController.
 */
@Configuration
public class ApiSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        // One JSON 401 response for "no credentials" AND "wrong credentials".
        // The default Basic entry point calls response.sendError(401); the
        // servlet container then forwards to /error, which belongs to the
        // website security chain and was redirected to /login (HTTP 302).
        // Writing the 401 ourselves avoids that error dispatch completely.
        AuthenticationEntryPoint jsonEntryPoint = (request, response, e) -> {
            response.setStatus(401);
            response.setHeader("WWW-Authenticate", "Basic realm=\"PulseLink API\"");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(json(401, "Unauthorized",
                    "Login required or wrong username/password. Send valid HTTP Basic credentials.",
                    request.getRequestURI()));
        };

        http.securityMatcher("/api/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/donors").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/donors/search").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/donors/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(jsonEntryPoint))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .securityContext(sc -> sc.securityContextRepository(new RequestAttributeSecurityContextRepository()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jsonEntryPoint)
                        .accessDeniedHandler((request, response, e) -> {
                            response.setStatus(403);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write(json(403, "Forbidden",
                                    "You are not allowed to do this.", request.getRequestURI()));
                        }));
        return http.build();
    }

    private static String json(int status, String error, String message, String path) {
        return "{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + message
                + "\",\"path\":\"" + path.replace("\"", "") + "\"}";
    }
}
