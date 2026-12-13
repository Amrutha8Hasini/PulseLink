package com.pulselink;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PulseLink - Blood Donor Finder and Management System.
 *
 * Started from the original console program BloodDonorFinder.java
 * (six team members) and turned into a full-stack web application:
 * Vaadin (Java UI) -> Spring Boot services -> Spring Data MongoDB -> MongoDB.
 *
 * Original Member 6 main() menu is now the website navigation (MainLayout).
 */
@SpringBootApplication
@Theme("pulselink")
@Meta(name = "description", content = "PulseLink - find available blood donors near you in Mysuru.")
public class PulseLinkApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(PulseLinkApplication.class, args);
    }

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle("PulseLink | Blood Donor Finder");
        settings.addFavIcon("icon", "icons/favicon.svg", "64x64");
    }
}
