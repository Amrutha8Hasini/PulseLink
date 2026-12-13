package com.pulselink.views;

import com.pulselink.model.Role;
import com.pulselink.model.UserAccount;
import com.pulselink.security.CurrentUser;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;

import java.util.Optional;

// ============================================================
// MEMBER 6 - Navigation and integration of application operations
// ------------------------------------------------------------
// The original main() showed a numbered console menu:
//   1 Register  2/3 Search  4 Availability  5 Display  6 Update
//   7 Delete    8 Sort      9 Exit
// On the website the same operations are reached through this
// top navigation bar:
//   Register Donor (1) - Find Donors (2, 3) - My Availability (4)
//   Manage Donors (5, 6, 7, 8) - Logout (9)
// ============================================================
public class MainLayout extends Div implements RouterLayout, AfterNavigationObserver {

    private final Main content = new Main();
    private final Nav nav = new Nav();
    private final Header header = new Header();

    public MainLayout(CurrentUser currentUser) {
        addClassName("site");

        Optional<UserAccount> account = currentUser.get();
        boolean admin = account.map(a -> a.getRole() == Role.ADMIN).orElse(false);
        boolean loggedIn = account.isPresent();

        // ----- Brand -----
        Image logo = new Image("icons/logo.svg", "");
        logo.addClassName("brand-logo");
        Span name = new Span("PulseLink");
        name.addClassName("brand-name");
        Span sub = new Span("Blood Donor Finder");
        sub.addClassName("brand-sub");
        Div brandText = new Div(name, sub);
        brandText.addClassName("brand-text");
        RouterLink brand = new RouterLink("", HomeView.class);
        brand.add(logo, brandText);
        brand.addClassName("brand");

        // ----- Navigation links -----
        nav.addClassName("site-nav");
        nav.add(link("Home", HomeView.class));
        nav.add(link("Find Donors", FindDonorsView.class));
        if (!loggedIn || admin) {
            nav.add(link("Register", RegisterDonorView.class));
        }
        if (loggedIn) {
            nav.add(link("My Availability", AvailabilityView.class));
        }
        if (admin) {
            nav.add(link("Manage Donors", ManageDonorsView.class));
        }
        nav.add(link("About", AboutView.class));

        // ----- Right side: login / user + logout -----
        Div actions = new Div();
        actions.addClassName("header-actions");
        if (loggedIn) {
            UserAccount a = account.get();
            Span who = new Span(a.getUsername());
            who.addClassName("user-name");
            Span role = new Span(a.getRole() == Role.ADMIN ? "Administrator" : "Donor");
            role.addClassName("user-role");
            Div chip = new Div(Ui.avatar(a.getUsername()), new Div(who, role));
            chip.addClassName("user-chip");

            Button logout = new Button("Log out", Ui.icon(VaadinIcon.SIGN_OUT), e -> currentUser.logout());
            logout.addClassName("btn-outline");
            logout.addThemeVariants(ButtonVariant.LUMO_SMALL);
            actions.add(chip, logout);
        } else {
            RouterLink login = new RouterLink("Log in", LoginView.class);
            login.addClassName("nav-login");
            RouterLink cta = new RouterLink("Become a donor", RegisterDonorView.class);
            cta.addClassName("nav-cta");
            actions.add(login, cta);
        }

        // ----- Mobile menu toggle -----
        Button menu = new Button(VaadinIcon.MENU.create(), e -> {
            boolean open = header.getElement().getClassList().contains("menu-open");
            header.getElement().getClassList().set("menu-open", !open);
        });
        menu.addClassName("menu-toggle");
        menu.getElement().setAttribute("aria-label", "Open navigation menu");

        Div navWrap = new Div(nav, actions);
        navWrap.addClassName("nav-wrap");

        Div inner = new Div(brand, menu, navWrap);
        inner.addClassName("header-inner");
        header.add(inner);
        header.addClassName("site-header");

        content.addClassName("site-main");

        add(header, content, buildFooter());
    }

    private RouterLink link(String text, Class<? extends Component> view) {
        RouterLink link = new RouterLink(text, view);
        link.setHighlightCondition(HighlightConditions.sameLocation());
        link.addClassName("nav-link");
        return link;
    }

    private Footer buildFooter() {
        Image logo = new Image("icons/logo.svg", "");
        logo.addClassName("brand-logo");
        Span name = new Span("PulseLink");
        name.addClassName("brand-name");
        Div brand = new Div(logo, name);
        brand.addClassName("footer-brand");
        Paragraph about = new Paragraph("Connecting people who need blood with willing donors in Mysuru. "
                + "A Java Experiential Learning project, NIE Mysore.");

        Div col1 = new Div(brand, about);
        col1.addClassName("footer-col");

        Div col2 = new Div(new Span("Explore"),
                new RouterLink("Find Donors", FindDonorsView.class),
                new RouterLink("Register as a Donor", RegisterDonorView.class),
                new RouterLink("About PulseLink", AboutView.class));
        col2.addClassNames("footer-col", "footer-links");

        // Public REST search example (full API is documented in the README).
        Anchor api = new Anchor("api/donors/search?bloodGroup=O%2B", "REST API (sample search)");
        api.setRouterIgnore(true);
        Anchor github = new Anchor("https://github.com/Amrutha8Hasini/PulseLink", "Source on GitHub");
        github.setTarget("_blank");
        Div col3 = new Div(new Span("Developers"), api, github);
        col3.addClassNames("footer-col", "footer-links");

        Div cols = new Div(col1, col2, col3);
        cols.addClassName("footer-cols");

        Paragraph legal = new Paragraph("Educational project. Registration does not establish medical eligibility "
                + "to donate blood - eligibility is always confirmed by a licensed blood bank. "
                + "All demonstration names and numbers are fictional.");
        legal.addClassName("footer-legal");

        Div inner = new Div(cols, legal);
        inner.addClassName("footer-inner");
        Footer footer = new Footer(inner);
        footer.addClassName("site-footer");
        return footer;
    }

    @Override
    public void showRouterLayoutContent(HasElement view) {
        content.getElement().removeAllChildren();
        if (view != null) {
            content.getElement().appendChild(view.getElement());
        }
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        // Close the mobile menu after choosing a page.
        header.getElement().getClassList().remove("menu-open");
    }
}
