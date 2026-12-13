package com.pulselink.security;

import com.pulselink.views.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Security for the Vaadin website.
 *
 * - Pages declare who may open them with @AnonymousAllowed / @RolesAllowed.
 * - Vaadin's built-in CSRF protection stays switched on for the UI.
 * - Form login uses our LoginView; logout returns to the home page.
 *
 * The REST API has its own rules in ApiSecurityConfig.
 */
@EnableWebSecurity
@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        new AntPathRequestMatcher("/images/**"),
                        new AntPathRequestMatcher("/icons/**"),
                        new AntPathRequestMatcher("/actuator/health"),
                        // Spring's error page must not redirect to the login view
                        new AntPathRequestMatcher("/error")
                ).permitAll());

        super.configure(http);

        setLoginView(http, LoginView.class, "/");
    }
}
