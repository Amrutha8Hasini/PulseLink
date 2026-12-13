package com.pulselink.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** About PulseLink: purpose, problem, solution, how it works, privacy. */
@Route(value = "about", layout = MainLayout.class)
@PageTitle("About | PulseLink")
@AnonymousAllowed
public class AboutView extends Div {

    public AboutView() {
        addClassNames("page", "about-page");

        add(Ui.pageHeader("About", "About PulseLink",
                "A blood donor finder built by a team of six third-semester Computer Science students at NIE Mysore "
                        + "for the Java Experiential Learning course."));

        Div grid = new Div(
                block(VaadinIcon.FLAG_O, "Purpose",
                        "Help patients, families and hospitals in Mysuru reach a willing donor of the right blood "
                                + "group quickly, while keeping donors in control of their own information."),
                block(VaadinIcon.EXCLAMATION_CIRCLE_O, "The problem",
                        "In an emergency, families often search for donors through phone calls and forwarded "
                                + "messages. Lists go out of date, nobody knows who is available, and donors' phone "
                                + "numbers end up shared far beyond their consent."),
                block(VaadinIcon.LIGHTBULB, "Our solution",
                        "A single, searchable donor registry. Donors register once, choose whether they are "
                                + "available, and receive contact requests instead of publishing their number. "
                                + "Administrators keep the records accurate."),
                block(VaadinIcon.COGS, "How it is built",
                        "Java throughout: a Vaadin Flow user interface, Spring Boot services and a REST API, "
                                + "Spring Security for logins, and MongoDB for permanent storage - all started "
                                + "together with Docker Compose."));
        grid.addClassName("about-grid");
        add(grid);

        Div how = new Div(new H2("How PulseLink works"), steps());
        how.addClassNames("card", "about-how");
        add(how);

        Div privacy = new Div(new H2("Privacy and disclaimers"), list(
                "Public search shows only a donor's name, blood group, area and availability. Phone numbers and ages are never shown publicly.",
                "Contact requests are delivered only to the chosen donor, who decides whether to respond.",
                "Donors can mark themselves unavailable at any time; they then disappear from search results immediately.",
                "Registration does not establish medical eligibility to donate blood. Eligibility is always assessed by a licensed blood bank or hospital.",
                "PulseLink is an educational project, not a medical service. In an emergency, contact your nearest hospital or blood bank directly.",
                "All demonstration donors and phone numbers in this project are fictional."));
        privacy.addClassNames("card", "about-privacy");
        add(privacy);
    }

    private Div block(VaadinIcon icon, String title, String text) {
        Icon i = icon.create();
        i.addClassName("about-icon");
        Div card = new Div(i, new H2(title), new Paragraph(text));
        card.addClassNames("card", "about-block");
        return card;
    }

    private Div steps() {
        String[][] steps = {
                {"Register", "A donor fills in their ID, name, age, blood group, area and phone, creates a login and gives consent."},
                {"Stay up to date", "Donors switch between Available and Unavailable from My Availability."},
                {"Search", "Anyone picks a blood group and area. PulseLink lists only available donors - or widens the search to every area."},
                {"Connect", "The requester sends a contact request; the donor sees it and calls back if they can help."},
                {"Manage", "Administrators view, sort, edit and remove donor records."}};
        Div list = new Div();
        list.addClassName("about-steps");
        int n = 1;
        for (String[] s : steps) {
            Span num = new Span(String.valueOf(n++));
            num.addClassName("step-number");
            Span t = new Span(s[0]);
            t.addClassName("about-step-title");
            Div text = new Div(t, new Paragraph(s[1]));
            Div row = new Div(num, text);
            row.addClassName("about-step");
            list.add(row);
        }
        return list;
    }

    private UnorderedList list(String... items) {
        UnorderedList ul = new UnorderedList();
        for (String s : items) {
            ul.add(new ListItem(s));
        }
        ul.addClassName("about-list");
        return ul;
    }
}
