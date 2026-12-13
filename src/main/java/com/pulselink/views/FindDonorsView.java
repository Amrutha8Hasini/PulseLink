package com.pulselink.views;

import com.pulselink.model.Donor;
import com.pulselink.service.ContactRequestService;
import com.pulselink.service.DonorService;
import com.pulselink.service.DonorValidator;
import com.pulselink.service.ValidationException;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

// ============================================================
// MEMBER 4 - Donor search (web version)
// ------------------------------------------------------------
// "Search" with a location   -> searchByBloodGroupAndLocation()
// "Search" without location  -> searchByBloodGroup()
// "Search all locations"     -> searchByBloodGroup()
// Results come from MongoDB through DonorService.
// ============================================================
@Route(value = "find", layout = MainLayout.class)
@PageTitle("Find Donors | PulseLink")
@AnonymousAllowed
public class FindDonorsView extends Div implements BeforeEnterObserver {

    private final DonorService donorService;
    private final ContactRequestService contactRequestService;

    private final Select<String> bloodGroup = new Select<>();
    private final TextField location = new TextField("Location / area");
    private final Div summary = new Div();
    private final Div results = new Div();

    public FindDonorsView(DonorService donorService, ContactRequestService contactRequestService) {
        this.donorService = donorService;
        this.contactRequestService = contactRequestService;
        addClassNames("page", "find-page");

        add(Ui.pageHeader("Find donors", "Find available blood donors",
                "Choose a blood group and, optionally, an area of Mysuru. Only donors who are currently "
                        + "available are shown, and phone numbers are never displayed."));

        add(searchPanel());

        summary.addClassName("results-summary");
        results.addClassName("results-grid");
        add(summary, results);

        showIntro();
    }

    private Div searchPanel() {
        bloodGroup.setLabel("Blood group");
        bloodGroup.setItems(DonorValidator.BLOOD_GROUP_LIST);
        bloodGroup.setPlaceholder("Select group");
        bloodGroup.setRequiredIndicatorVisible(true);
        bloodGroup.addValueChangeListener(e -> bloodGroup.setInvalid(false));

        location.setPlaceholder("e.g. Gokulam (leave empty for all areas)");
        location.setPrefixComponent(VaadinIcon.MAP_MARKER.create());
        location.setClearButtonVisible(true);
        location.setMaxLength(DonorValidator.MAX_TEXT_LENGTH);
        location.addKeyPressListener(Key.ENTER, e -> search());

        List<String> areas = donorService.knownLocations();
        if (!areas.isEmpty()) {
            location.setHelperText("Areas in the registry: " + String.join(", ", areas.subList(0, Math.min(6, areas.size())))
                    + (areas.size() > 6 ? " ..." : ""));
        }

        Button search = new Button("Search", Ui.icon(VaadinIcon.SEARCH), e -> search());
        search.addClassName("btn-primary");

        Button allAreas = new Button("Search all locations", Ui.icon(VaadinIcon.GLOBE), e -> searchAllLocations());
        allAreas.addClassName("btn-outline");

        Button clear = new Button("Clear filters", Ui.icon(VaadinIcon.CLOSE_SMALL), e -> clearFilters());
        clear.addClassName("btn-ghost");

        Div fields = new Div(bloodGroup, location);
        fields.addClassName("search-fields");
        Div buttons = new Div(search, allAreas, clear);
        buttons.addClassName("search-buttons");

        Div panel = new Div(fields, buttons);
        panel.addClassNames("card", "search-panel");
        return panel;
    }

    /** Opening /find?bloodGroup=O%2B from the home page runs the search at once. */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("bloodGroup")
                .map(v -> v.replace(' ', '+').trim().toUpperCase())
                .filter(DonorValidator.BLOOD_GROUP_LIST::contains)
                .ifPresent(group -> {
                    bloodGroup.setValue(group);
                    searchAllLocations();
                });
    }

    /** Main search button. */
    private void search() {
        if (!checkGroup()) {
            return;
        }
        if (location.getValue().isBlank()) {
            searchAllLocations();
            return;
        }
        try {
            List<Donor> found = donorService.searchByBloodGroupAndLocation(bloodGroup.getValue(), location.getValue());
            showResults(found, bloodGroup.getValue(), location.getValue().trim());
        } catch (ValidationException e) {
            Ui.error(e.firstMessage());
        }
    }

    /** Search irrespective of location (original searchByBloodGroup). */
    private void searchAllLocations() {
        if (!checkGroup()) {
            return;
        }
        List<Donor> found = donorService.searchByBloodGroup(bloodGroup.getValue());
        showResults(found, bloodGroup.getValue(), null);
    }

    private boolean checkGroup() {
        if (bloodGroup.getValue() == null) {
            bloodGroup.setErrorMessage("Please choose a blood group.");
            bloodGroup.setInvalid(true);
            return false;
        }
        return true;
    }

    private void clearFilters() {
        bloodGroup.clear();
        bloodGroup.setInvalid(false);
        location.clear();
        showIntro();
    }

    private void showIntro() {
        summary.removeAll();
        results.removeAll();
        if (donorService.noDonorRecords()) {
            results.add(Ui.emptyState(VaadinIcon.USERS, "No donor records available.",
                    "Be the first to join the PulseLink donor list."));
            return;
        }
        results.add(Ui.emptyState(VaadinIcon.SEARCH, "Start a search",
                "Pick a blood group above. Add an area to narrow the results, or search all locations."));
    }

    private void showResults(List<Donor> found, String group, String area) {
        summary.removeAll();
        results.removeAll();

        String where = area == null ? "all locations" : "\"" + area + "\"";
        Span count = new Span(found.size() + (found.size() == 1 ? " available donor" : " available donors"));
        count.addClassName("summary-count");
        Span detail = new Span(" for " + group + " in " + where);
        summary.add(count, detail);

        if (found.isEmpty()) {
            Div empty;
            if (area != null) {
                Button expand = new Button("Search " + group + " in all locations", Ui.icon(VaadinIcon.GLOBE),
                        e -> searchAllLocations());
                expand.addClassName("btn-primary");
                empty = Ui.emptyState(VaadinIcon.FROWN_O, "No available donors found!",
                        "Nobody with " + group + " is available in " + area + " right now. "
                                + "Expand your search irrespective of location.", expand);
            } else {
                empty = Ui.emptyState(VaadinIcon.FROWN_O, "No available donors found!",
                        "No " + group + " donors are available at the moment. Please contact your nearest blood bank.");
            }
            results.add(empty);
            return;
        }

        for (Donor d : found) {
            results.add(donorCard(d));
        }
    }

    private Div donorCard(Donor d) {
        Span name = new Span(d.getName());
        name.addClassName("donor-name");
        Div title = new Div(name, Ui.iconText(VaadinIcon.MAP_MARKER, d.getLocation()));
        title.addClassName("donor-title");

        Div top = new Div(Ui.avatar(d.getName()), title, Ui.bloodBadge(d.getBloodGroup()));
        top.addClassName("donor-top");

        Div meta = new Div(Ui.availabilityBadge(d.isAvailable()),
                Ui.iconText(VaadinIcon.LOCK, "Phone kept private"));
        meta.addClassName("donor-meta");

        Div card = new Div(top, meta);
        card.addClassNames("card", "donor-card");

        if (d.isConsentToContact()) {
            Button contact = new Button("Request contact", Ui.icon(VaadinIcon.ENVELOPE_O), e -> openContactDialog(d));
            contact.addClassNames("btn-outline", "btn-block");
            card.add(contact);
        }
        return card;
    }

    /** Consent-based contact request form. */
    private void openContactDialog(Donor d) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Request contact with " + d.getName());
        dialog.addClassName("pl-dialog");

        Paragraph intro = new Paragraph("Your details are shared only with this donor, who decides whether to call "
                + "you back. The donor's number is not shown to you.");
        intro.addClassName("dialog-intro");

        TextField name = new TextField("Your name");
        name.setRequired(true);
        name.setMaxLength(60);
        TextField phone = new TextField("Your phone number");
        phone.setRequired(true);
        phone.setMaxLength(10);
        phone.setAllowedCharPattern("[0-9]");
        phone.setHelperText("10 digits");
        TextField hospital = new TextField("Hospital / blood bank");
        hospital.setRequired(true);
        hospital.setMaxLength(80);
        TextArea message = new TextArea("Message (optional)");
        message.setMaxLength(300);
        message.setPlaceholder("e.g. Required for surgery on Friday at 10 AM");
        Checkbox genuine = new Checkbox("I am requesting blood for a genuine medical need.");

        Div form = new Div(intro, name, phone, hospital, message, genuine);
        form.addClassName("dialog-form");
        dialog.add(form);

        Button cancel = new Button("Cancel", e -> dialog.close());
        cancel.addClassName("btn-outline");
        Button send = new Button("Send request", Ui.icon(VaadinIcon.PAPERPLANE), e -> {
            name.setInvalid(false);
            phone.setInvalid(false);
            hospital.setInvalid(false);
            if (!genuine.getValue()) {
                Ui.error("Please confirm the request is for a genuine medical need.");
                return;
            }
            try {
                contactRequestService.sendRequest(d.getId(), name.getValue(), phone.getValue(),
                        hospital.getValue(), message.getValue());
                dialog.close();
                Ui.success("Request sent. " + d.getName() + " will see your details and can call you back.");
            } catch (ValidationException ex) {
                ex.getFieldErrors().forEach((field, msg) -> {
                    switch (field) {
                        case "requesterName" -> { name.setErrorMessage(msg); name.setInvalid(true); }
                        case "requesterPhone" -> { phone.setErrorMessage(msg); phone.setInvalid(true); }
                        case "hospital" -> { hospital.setErrorMessage(msg); hospital.setInvalid(true); }
                        default -> Ui.error(msg);
                    }
                });
            }
        });
        send.addClassName("btn-primary");
        dialog.getFooter().add(cancel, send);
        dialog.open();
        name.focus();
    }
}
