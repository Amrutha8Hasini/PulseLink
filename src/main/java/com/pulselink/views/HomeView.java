package com.pulselink.views;

import com.pulselink.service.DonorService;
import com.pulselink.service.DonorValidator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;
import java.util.Map;

/** Landing page: what PulseLink is and the two main actions. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("PulseLink | Find blood donors in Mysuru")
@AnonymousAllowed
public class HomeView extends Div {

    public HomeView(DonorService donorService) {
        addClassName("home");
        add(hero(donorService), howItWorks(), bloodGroups(), callToAction());
    }

    private Section hero(DonorService donorService) {
        Span pill = new Span(new Span(), new Span("Mysuru donor network"));
        pill.addClassName("hero-pill");
        pill.getChildren().findFirst().ifPresent(c -> c.getElement().getClassList().add("pulse-dot"));

        H1 title = new H1("Find a willing blood donor when every minute matters.");
        title.addClassName("hero-title");

        Paragraph text = new Paragraph("PulseLink connects patients, families and hospitals with registered "
                + "volunteer donors. Search by blood group and area, see who is available right now, "
                + "and send a contact request - donors' phone numbers stay private.");
        text.addClassName("hero-text");

        Button find = new Button("Find a Donor", Ui.icon(VaadinIcon.SEARCH),
                e -> getUI().ifPresent(ui -> ui.navigate(FindDonorsView.class)));
        find.addClassName("btn-primary");
        Button register = new Button("Register as a Donor", Ui.icon(VaadinIcon.HEART),
                e -> getUI().ifPresent(ui -> ui.navigate(RegisterDonorView.class)));
        register.addClassName("btn-outline");
        Div ctas = new Div(find, register);
        ctas.addClassName("hero-ctas");

        long available = donorService.availableDonors();
        long total = donorService.totalDonors();
        Span note = new Span(available + " of " + total + " registered donors are available today");
        note.addClassName("hero-note");

        Div left = new Div(pill, title, text, ctas, note);
        left.addClassName("hero-copy");

        Section hero = new Section(left, heroCard());
        hero.addClassName("hero");
        return hero;
    }

    /** Decorative example of a search result card (fictional). */
    private Div heroCard() {
        Div head = new Div(new Span("Urgent request"), Ui.bloodBadge("O-"));
        head.addClassName("preview-head");

        Div row1 = previewRow("Meghana H.", "Kuvempunagar", true);
        Div row2 = previewRow("Harish K.", "Chamundipuram", false);
        Div row3 = previewRow("Tejas G.", "Vijayanagar", true);

        Paragraph foot = new Paragraph("Only available donors appear in search results.");
        foot.addClassName("preview-foot");

        Div card = new Div(head, row1, row2, row3, foot);
        card.addClassNames("card", "hero-card");
        card.getElement().setAttribute("aria-hidden", "true");
        return card;
    }

    private Div previewRow(String name, String area, boolean available) {
        Span n = new Span(name);
        n.addClassName("preview-name");
        Div info = new Div(n, Ui.iconText(VaadinIcon.MAP_MARKER, area));
        info.addClassName("preview-info");
        Div row = new Div(Ui.avatar(name), info, Ui.availabilityBadge(available));
        row.addClassName("preview-row");
        return row;
    }

    private Section howItWorks() {
        H2 title = new H2("How PulseLink works");
        Paragraph sub = new Paragraph("Three simple steps between a request and a willing donor.");
        sub.addClassName("section-sub");

        Div steps = new Div(
                step("1", VaadinIcon.USER_HEART, "Donors register",
                        "Volunteers add their blood group, area and phone number, and agree to be listed."),
                step("2", VaadinIcon.SEARCH, "Search by group and area",
                        "Pick one of the eight blood groups and an area. Only donors marked available are shown."),
                step("3", VaadinIcon.PHONE, "Request contact with consent",
                        "Send a contact request. The donor sees it and calls back - their number is never published."));
        steps.addClassName("steps");

        Section s = new Section(title, sub, steps);
        s.addClassNames("section", "how");
        return s;
    }

    private Div step(String number, VaadinIcon icon, String title, String text) {
        Icon i = icon.create();
        i.addClassName("step-icon");
        Span num = new Span(number);
        num.addClassName("step-number");
        Div top = new Div(i, num);
        top.addClassName("step-top");
        Div card = new Div(top, new H3(title), new Paragraph(text));
        card.addClassNames("card", "step");
        return card;
    }

    private Section bloodGroups() {
        H2 title = new H2("Search by blood group");
        Paragraph sub = new Paragraph("All eight standard blood groups are supported.");
        sub.addClassName("section-sub");

        Div chips = new Div();
        chips.addClassName("group-chips");
        List<String> groups = DonorValidator.BLOOD_GROUP_LIST;
        for (String g : groups) {
            RouterLink chip = new RouterLink(g, FindDonorsView.class);
            chip.setQueryParameters(QueryParameters.simple(Map.of("bloodGroup", g)));
            chip.addClassName("group-chip");
            chips.add(chip);
        }
        Section s = new Section(title, sub, chips);
        s.addClassNames("section", "groups");
        return s;
    }

    private Section callToAction() {
        H2 title = new H2("One donation can help save up to three lives.");
        Paragraph text = new Paragraph("Join the PulseLink donor list. You stay in control: switch your "
                + "availability on or off at any time.");
        Button join = new Button("Register as a Donor",
                e -> getUI().ifPresent(ui -> ui.navigate(RegisterDonorView.class)));
        join.addClassName("btn-light");
        Div band = new Div(new Div(title, text), join);
        band.addClassName("cta-band");
        Section s = new Section(band);
        s.addClassName("section");
        return s;
    }
}
