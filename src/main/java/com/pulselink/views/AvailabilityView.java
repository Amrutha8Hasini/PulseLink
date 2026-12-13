package com.pulselink.views;

import com.pulselink.model.ContactRequest;
import com.pulselink.model.Donor;
import com.pulselink.security.CurrentUser;
import com.pulselink.service.ContactRequestService;
import com.pulselink.service.DonorService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

// ============================================================
// MEMBER 5 - updateAvailability() for the logged-in donor
// ------------------------------------------------------------
// Original menu option 4 asked for a donor ID and then
// "1. Available / 2. Not Available". Here the donor is the
// logged-in user, so they can only ever change their own record.
// ============================================================
@Route(value = "availability", layout = MainLayout.class)
@PageTitle("My Availability | PulseLink")
@RolesAllowed({"DONOR", "ADMIN"})
public class AvailabilityView extends Div {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a").withZone(ZoneId.of("Asia/Kolkata"));

    private final DonorService donorService;
    private final ContactRequestService contactRequestService;
    private final int donorId;

    private final Div statusCard = new Div();
    private final Div requestsCard = new Div();

    public AvailabilityView(DonorService donorService, ContactRequestService contactRequestService,
                            CurrentUser currentUser) {
        this.donorService = donorService;
        this.contactRequestService = contactRequestService;
        addClassNames("page", "availability-page");

        add(Ui.pageHeader("Your donor profile", "My availability",
                "Let people know whether you can donate right now. Changes appear in search results immediately."));

        Optional<Integer> id = currentUser.donorId();
        if (id.isEmpty() || donorService.findDonor(id.get()) == null) {
            this.donorId = -1;
            Button manage = new Button("Open Manage Donors", Ui.icon(VaadinIcon.TABLE),
                    e -> getUI().ifPresent(ui -> ui.navigate(ManageDonorsView.class)));
            manage.addClassName("btn-primary");
            add(Ui.emptyState(VaadinIcon.USER_CARD, "No donor record is linked to this account.",
                    currentUser.isAdmin()
                            ? "Administrators change any donor's availability from the Manage Donors page."
                            : "Your donor record may have been removed by an administrator.",
                    currentUser.isAdmin() ? new Div(manage) : new Div()));
            return;
        }
        this.donorId = id.get();

        statusCard.addClassNames("card", "status-card");
        requestsCard.addClassNames("card", "requests-card");
        Div layout = new Div(statusCard, requestsCard);
        layout.addClassName("availability-layout");
        add(layout);

        renderStatus();
        renderRequests();
    }

    private void renderStatus() {
        statusCard.removeAll();
        Donor d = donorService.getDonor(donorId);

        Span name = new Span(d.getName());
        name.addClassName("profile-name");
        Div title = new Div(name, Ui.iconText(VaadinIcon.MAP_MARKER, d.getLocation()));
        title.addClassName("donor-title");
        Div head = new Div(Ui.avatar(d.getName()), title, Ui.bloodBadge(d.getBloodGroup()));
        head.addClassName("donor-top");

        Div details = new Div(
                detail("Donor ID", String.valueOf(d.getId())),
                detail("Age", String.valueOf(d.getAge())),
                detail("Phone", d.getPhone()),
                detail("Status", d.getAvailabilityLabel()));
        details.addClassName("detail-grid");

        // Available / Unavailable toggle
        Button availableBtn = new Button("Available", Ui.icon(VaadinIcon.CHECK_CIRCLE), e -> change(true));
        Button unavailableBtn = new Button("Unavailable", Ui.icon(VaadinIcon.BAN), e -> change(false));
        availableBtn.addClassNames("toggle-option", "toggle-available");
        unavailableBtn.addClassNames("toggle-option", "toggle-unavailable");
        (d.isAvailable() ? availableBtn : unavailableBtn).addClassName("selected");
        availableBtn.getElement().setAttribute("aria-pressed", String.valueOf(d.isAvailable()));
        unavailableBtn.getElement().setAttribute("aria-pressed", String.valueOf(!d.isAvailable()));
        Div toggle = new Div(availableBtn, unavailableBtn);
        toggle.addClassName("availability-toggle");
        toggle.getElement().setAttribute("role", "group");
        toggle.getElement().setAttribute("aria-label", "Availability");

        Paragraph hint = new Paragraph(d.isAvailable()
                ? "You are visible in donor search results."
                : "You are hidden from donor search results until you switch back to Available.");
        hint.addClassName("toggle-hint");

        H2 h = new H2("Availability");
        statusCard.add(head, details, h, toggle, hint);
    }

    private Div detail(String label, String value) {
        Span l = new Span(label);
        l.addClassName("detail-label");
        Span v = new Span(value);
        v.addClassName("detail-value");
        Div box = new Div(l, v);
        box.addClassName("detail");
        return box;
    }

    private void change(boolean available) {
        Donor d = donorService.getDonor(donorId);
        if (d.isAvailable() == available) {
            return;
        }
        donorService.updateAvailability(donorId, available);
        Ui.success("Availability updated successfully! You are now "
                + (available ? "Available." : "Unavailable."));
        renderStatus();
    }

    private void renderRequests() {
        requestsCard.removeAll();
        H3 title = new H3("Contact requests");
        Paragraph sub = new Paragraph("People who need blood and asked you to get in touch. "
                + "Calling back is always your choice.");
        sub.addClassName("section-sub");
        requestsCard.add(title, sub);

        List<ContactRequest> requests = contactRequestService.requestsForDonor(donorId);
        if (requests.isEmpty()) {
            requestsCard.add(Ui.emptyState(VaadinIcon.ENVELOPE_OPEN_O, "No requests yet",
                    "When someone sends you a request from Find Donors, it will appear here."));
            return;
        }
        for (ContactRequest r : requests) {
            Span who = new Span(r.getRequesterName());
            who.addClassName("request-name");
            Span when = new Span(WHEN.format(r.getCreatedAt()));
            when.addClassName("request-when");
            Div top = new Div(who, when);
            top.addClassName("request-top");

            Anchor call = new Anchor("tel:" + r.getRequesterPhone(), r.getRequesterPhone());
            call.addClassName("request-phone");
            Div info = new Div(Ui.iconText(VaadinIcon.HOSPITAL, r.getHospital()),
                    new Span(VaadinIcon.PHONE.create(), call));
            info.addClassName("request-info");

            Div item = new Div(top, info);
            if (r.getMessage() != null && !r.getMessage().isBlank()) {
                Paragraph msg = new Paragraph("“" + r.getMessage() + "”");
                msg.addClassName("request-message");
                item.add(msg);
            }
            Button dismiss = new Button("Dismiss", e -> {
                contactRequestService.deleteRequest(r.getId(), donorId);
                Ui.success("Request dismissed.");
                renderRequests();
            });
            dismiss.addClassName("btn-ghost");
            item.add(dismiss);
            item.addClassName("request-item");
            requestsCard.add(item);
        }
    }
}
