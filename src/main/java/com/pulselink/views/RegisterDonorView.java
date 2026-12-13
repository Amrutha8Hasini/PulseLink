package com.pulselink.views;

import com.pulselink.model.Donor;
import com.pulselink.security.CurrentUser;
import com.pulselink.service.AccountService;
import com.pulselink.service.DonorService;
import com.pulselink.service.DonorValidator;
import com.pulselink.service.DuplicateDonorException;
import com.pulselink.service.ValidationException;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.HashMap;
import java.util.Map;

// ============================================================
// MEMBER 3 - Donor registration (web version)
// ------------------------------------------------------------
// The Scanner questions of registerDonor() are now form fields.
// Each field is checked as soon as it changes (frontend), using the
// same DonorValidator rules, and DonorService.registerDonor() checks
// everything again on the server before saving to MongoDB.
// ============================================================
@Route(value = "register", layout = MainLayout.class)
@PageTitle("Register as a Donor | PulseLink")
@AnonymousAllowed
public class RegisterDonorView extends Div {

    private static final String AVAILABLE = "Available";
    private static final String NOT_AVAILABLE = "Not Available";

    private final DonorService donorService;
    private final AccountService accountService;
    private final DonorValidator validator;
    private final boolean adminMode;

    private final IntegerField donorId = new IntegerField("Donor ID");
    private final TextField name = new TextField("Full name");
    private final IntegerField age = new IntegerField("Age");
    private final Select<String> bloodGroup = new Select<>();
    private final TextField location = new TextField("Location / area");
    private final TextField phone = new TextField("Phone number");
    private final RadioButtonGroup<String> availability = new RadioButtonGroup<>("Availability status");

    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirm = new PasswordField("Confirm password");

    private final Checkbox consent = new Checkbox("I agree that PulseLink may list my name, blood group, area and "
            + "availability in search results and forward contact requests to me. My phone number will not be shown publicly.");
    private final Checkbox eligibility = new Checkbox("I understand that registering does not establish medical "
            + "eligibility to donate blood. Eligibility is confirmed by a licensed blood bank at the time of donation.");

    private final Map<String, HasValidation> fieldsByName = new HashMap<>();
    private final Div formCard = new Div();
    private final Div resultBox = new Div();

    public RegisterDonorView(DonorService donorService, AccountService accountService,
                             DonorValidator validator, CurrentUser currentUser) {
        this.donorService = donorService;
        this.accountService = accountService;
        this.validator = validator;
        this.adminMode = currentUser.isAdmin();
        addClassNames("page", "register-page");

        add(Ui.pageHeader("Join the donor list", adminMode ? "Register a new donor" : "Register as a donor",
                "Takes about a minute. You can switch your availability on or off at any time after logging in."));

        if (currentUser.isLoggedIn() && !adminMode) {
            add(Ui.alert("info", VaadinIcon.INFO_CIRCLE, "You are already registered.",
                    "Use My Availability to view your details and change your status."));
            return;
        }

        resultBox.addClassName("result-box");
        add(resultBox);
        buildForm();
        add(formCard);
    }

    private void buildForm() {
        // ----- Donor details (original fields) -----
        donorId.setMin(1);
        donorId.setStepButtonsVisible(true);
        donorId.setRequiredIndicatorVisible(true);
        donorId.setHelperText("A positive number that is not used yet. Suggested: " + donorService.suggestNextDonorId());
        donorId.setValue(donorService.suggestNextDonorId());

        name.setRequired(true);
        name.setMaxLength(DonorValidator.MAX_TEXT_LENGTH);

        age.setMin(DonorValidator.MIN_AGE);
        age.setMax(DonorValidator.MAX_AGE);
        age.setRequiredIndicatorVisible(true);
        age.setHelperText("18 to 65 years");

        bloodGroup.setLabel("Blood group");
        bloodGroup.setItems(DonorValidator.BLOOD_GROUP_LIST);
        bloodGroup.setPlaceholder("Select group");
        bloodGroup.setRequiredIndicatorVisible(true);

        location.setRequired(true);
        location.setMaxLength(DonorValidator.MAX_TEXT_LENGTH);
        location.setPlaceholder("e.g. Gokulam");
        location.setHelperText("Your area in Mysuru - people search by this name");

        phone.setRequired(true);
        phone.setMaxLength(10);
        phone.setAllowedCharPattern("[0-9]");
        phone.setHelperText("Exactly 10 digits. Never shown publicly.");
        phone.setPrefixComponent(VaadinIcon.PHONE.create());

        availability.setItems(AVAILABLE, NOT_AVAILABLE);
        availability.setValue(AVAILABLE);

        // Frontend validation: check each field as the user fills it in.
        fieldsByName.put("id", donorId);
        fieldsByName.put("name", name);
        fieldsByName.put("age", age);
        fieldsByName.put("bloodGroup", bloodGroup);
        fieldsByName.put("location", location);
        fieldsByName.put("phone", phone);
        fieldsByName.put("username", username);
        fieldsByName.put("password", password);

        donorId.addValueChangeListener(e -> checkField(donorId, () -> {
            validator.readDonorId(donorId.getValue());
            if (donorService.donorIdExists(donorId.getValue())) {
                throw new DuplicateDonorException("id", "Donor ID already exists!");
            }
        }));
        name.addValueChangeListener(e -> checkField(name, () -> validator.readText("name", name.getValue())));
        age.addValueChangeListener(e -> checkField(age, () -> validator.readAge(age.getValue())));
        bloodGroup.addValueChangeListener(e -> checkField(bloodGroup, () -> validator.readBloodGroup(bloodGroup.getValue())));
        location.addValueChangeListener(e -> checkField(location, () -> validator.readText("location", location.getValue())));
        phone.addValueChangeListener(e -> checkField(phone, () -> validator.readPhone(phone.getValue(), null)));

        FormLayout donorForm = new FormLayout(donorId, name, age, bloodGroup, location, phone, availability);
        donorForm.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("560px", 2));
        donorForm.setColspan(availability, 2);

        // ----- Account (for login and My Availability) -----
        username.setMaxLength(30);
        username.setHelperText("3-30 characters: letters, numbers, . _ -");
        password.setHelperText("At least 8 characters");
        username.setRequired(!adminMode);
        password.setRequired(!adminMode);
        confirm.setRequired(!adminMode);
        username.addValueChangeListener(e -> username.setInvalid(false));

        FormLayout accountForm = new FormLayout(username, password, confirm);
        accountForm.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("560px", 2));
        accountForm.setColspan(username, 2);

        Paragraph accountNote = new Paragraph(adminMode
                ? "Optional for administrators: leave empty to register the donor without a login."
                : "You will use this to log in and update your availability.");
        accountNote.addClassName("section-note");

        consent.addClassName("consent-box");
        eligibility.addClassName("consent-box");

        Button submit = new Button("Register donor", Ui.icon(VaadinIcon.CHECK), e -> submit());
        submit.addClassName("btn-primary");
        Button reset = new Button("Clear form", e -> clearForm());
        reset.addClassName("btn-ghost");
        Div buttons = new Div(submit, reset);
        buttons.addClassName("form-buttons");

        formCard.add(sectionTitle("1", "Donor details"), donorForm,
                sectionTitle("2", "Login account"), accountNote, accountForm,
                sectionTitle("3", "Consent"), consent, eligibility,
                buttons);
        formCard.addClassNames("card", "form-card");
    }

    private Div sectionTitle(String number, String text) {
        Div badge = new Div(new com.vaadin.flow.component.html.Span(number));
        badge.addClassName("section-number");
        Div row = new Div(badge, new H2(text));
        row.addClassName("form-section-title");
        return row;
    }

    /** Runs one validator rule and shows its message under the field. */
    private void checkField(HasValidation field, Runnable rule) {
        try {
            rule.run();
            field.setInvalid(false);
        } catch (ValidationException ex) {
            field.setErrorMessage(ex.firstMessage());
            field.setInvalid(true);
        } catch (DuplicateDonorException ex) {
            field.setErrorMessage(ex.getMessage());
            field.setInvalid(true);
        }
    }

    private void submit() {
        resultBox.removeAll();

        if (!consent.getValue() || !eligibility.getValue()) {
            Ui.error("Please tick both consent boxes to continue.");
            return;
        }
        boolean wantsAccount = !adminMode || !username.getValue().isBlank();
        if (wantsAccount && !password.getValue().equals(confirm.getValue())) {
            confirm.setErrorMessage("Passwords do not match.");
            confirm.setInvalid(true);
            return;
        }
        confirm.setInvalid(false);

        Donor d = new Donor();
        d.setId(donorId.getValue() == null ? 0 : donorId.getValue());
        d.setName(name.getValue());
        d.setAge(age.getValue() == null ? 0 : age.getValue());
        d.setBloodGroup(bloodGroup.getValue());
        d.setLocation(location.getValue());
        d.setPhone(phone.getValue());
        d.setAvailable(AVAILABLE.equals(availability.getValue()));
        d.setConsentToContact(true);

        try {
            Donor saved = wantsAccount
                    ? accountService.registerDonorWithAccount(d, username.getValue(), password.getValue())
                    : donorService.registerDonor(d);

            String login = AccountService.normalize(username.getValue());
            clearForm();
            String next = wantsAccount && !adminMode
                    ? "You can now log in as \"" + login + "\" to manage your availability."
                    : "The donor is now saved" + (saved.isAvailable() ? " and appears in search results." : ".");
            resultBox.add(Ui.alert("success", VaadinIcon.CHECK_CIRCLE, "Donor registered successfully!",
                    saved.getName() + " (ID " + saved.getId() + ", " + saved.getBloodGroup() + ") was added. " + next));
            Ui.success("Donor registered successfully!");
            resultBox.getElement().scrollIntoView();
        } catch (ValidationException ex) {
            ex.getFieldErrors().forEach(this::markField);
            Ui.error("Please correct the highlighted fields.");
        } catch (DuplicateDonorException ex) {
            markField(ex.getField(), ex.getMessage());
            Ui.error(ex.getMessage());
        }
    }

    private void markField(String field, String message) {
        HasValidation f = fieldsByName.get(field);
        if (f != null) {
            f.setErrorMessage(message);
            f.setInvalid(true);
        } else {
            Ui.error(message);
        }
    }

    private void clearForm() {
        name.clear();
        age.clear();
        bloodGroup.clear();
        location.clear();
        phone.clear();
        username.clear();
        password.clear();
        confirm.clear();
        consent.clear();
        eligibility.clear();
        availability.setValue(AVAILABLE);
        donorId.setValue(donorService.suggestNextDonorId());
        fieldsByName.values().forEach(f -> f.setInvalid(false));
        confirm.setInvalid(false);
    }
}
