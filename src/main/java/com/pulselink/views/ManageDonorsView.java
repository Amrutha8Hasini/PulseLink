package com.pulselink.views;

import com.pulselink.model.Donor;
import com.pulselink.service.DonorService;
import com.pulselink.service.DonorValidator;
import com.pulselink.service.DuplicateDonorException;
import com.pulselink.service.DonorNotFoundException;
import com.pulselink.service.ValidationException;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// ============================================================
// MEMBER 5 - Donor management (web version)
// MEMBER 6 - Alphabetical sorting
// ------------------------------------------------------------
// displayAllDonors()   -> the table + "Total / Available" line
// updateDonorDetails() -> Edit dialog
// updateAvailability() -> availability button in each row
// deleteDonor()        -> Delete with confirmation
// sortDonors()         -> rows are listed A-Z by name
// Administrators only.
// ============================================================
@Route(value = "manage", layout = MainLayout.class)
@PageTitle("Manage Donors | PulseLink")
@RolesAllowed("ADMIN")
public class ManageDonorsView extends Div {

    private static final String ALL = "All";

    private final DonorService donorService;

    private final Grid<Donor> grid = new Grid<>(Donor.class, false);
    private final TextField searchField = new TextField();
    private final Select<String> groupFilter = new Select<>();
    private final Select<String> availabilityFilter = new Select<>();
    private final Span totals = new Span();
    private final Div emptyBox = new Div();

    public ManageDonorsView(DonorService donorService) {
        this.donorService = donorService;
        addClassNames("page", "manage-page");

        add(Ui.pageHeader("Administration", "Manage donors",
                "View, search, edit and remove donor records. Rows are sorted alphabetically by name."));

        add(toolbar());
        configureGrid();

        Div tableCard = new Div(grid, emptyBox);
        tableCard.addClassNames("card", "table-card");
        add(tableCard);

        refresh();
    }

    private Div toolbar() {
        searchField.setPlaceholder("Search name, area, ID or phone");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refresh());
        searchField.addClassName("toolbar-search");

        List<String> groups = new ArrayList<>();
        groups.add(ALL);
        groups.addAll(DonorValidator.BLOOD_GROUP_LIST);
        groupFilter.setItems(groups);
        groupFilter.setValue(ALL);
        groupFilter.setPrefixComponent(VaadinIcon.DROP.create());
        groupFilter.addValueChangeListener(e -> refresh());

        availabilityFilter.setItems(ALL, "Available", "Not Available");
        availabilityFilter.setValue(ALL);
        availabilityFilter.addValueChangeListener(e -> refresh());

        Button reset = new Button("Reset", e -> {
            searchField.clear();
            groupFilter.setValue(ALL);
            availabilityFilter.setValue(ALL);
        });
        reset.addClassName("btn-ghost");

        Button add = new Button("Add donor", Ui.icon(VaadinIcon.PLUS),
                e -> getUI().ifPresent(ui -> ui.navigate(RegisterDonorView.class)));
        add.addClassName("btn-primary");

        Div filters = new Div(searchField, groupFilter, availabilityFilter, reset);
        filters.addClassName("toolbar-filters");

        totals.addClassName("totals-line");
        Div right = new Div(totals, add);
        right.addClassName("toolbar-right");

        Div bar = new Div(filters, right);
        bar.addClassName("toolbar");
        return bar;
    }

    private void configureGrid() {
        grid.addClassName("donor-grid");
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.setAllRowsVisible(true);

        grid.addColumn(Donor::getId).setHeader("ID").setAutoWidth(true).setFlexGrow(0).setSortable(true);
        grid.addComponentColumn(d -> {
            Span n = new Span(d.getName());
            n.addClassName("cell-name");
            Div cell = new Div(Ui.avatar(d.getName()), n);
            cell.addClassName("name-cell");
            return cell;
        }).setHeader("Name").setFlexGrow(2).setComparator(DonorService.byName()).setSortable(true);
        grid.addColumn(Donor::getAge).setHeader("Age").setAutoWidth(true).setFlexGrow(0).setSortable(true);
        grid.addComponentColumn(d -> Ui.bloodBadge(d.getBloodGroup())).setHeader("Group")
                .setAutoWidth(true).setFlexGrow(0).setComparator(Donor::getBloodGroup);
        grid.addColumn(Donor::getLocation).setHeader("Location").setFlexGrow(1).setSortable(true);
        grid.addColumn(Donor::getPhone).setHeader("Phone").setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(d -> Ui.availabilityBadge(d.isAvailable())).setHeader("Availability")
                .setAutoWidth(true).setFlexGrow(0).setComparator(Donor::isAvailable);
        grid.addComponentColumn(this::actions).setHeader("Actions").setAutoWidth(true).setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.END);
    }

    private Div actions(Donor d) {
        Button toggle = new Button(d.isAvailable() ? "Mark unavailable" : "Mark available", e -> {
            try {
                donorService.updateAvailability(d.getId(), !d.isAvailable());
                Ui.success("Availability updated successfully!");
            } catch (DonorNotFoundException ex) {
                Ui.error("Donor not found!");
            }
            refresh();
        });
        toggle.addThemeVariants(ButtonVariant.LUMO_SMALL);
        toggle.addClassName("btn-outline");

        Button edit = new Button(VaadinIcon.EDIT.create(), e -> openEditDialog(d));
        edit.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ICON);
        edit.addClassName("btn-icon-only");
        edit.getElement().setAttribute("aria-label", "Edit " + d.getName());
        edit.setTooltipText("Edit details");

        Button delete = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(d));
        delete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ICON);
        delete.addClassNames("btn-icon-only", "btn-icon-danger");
        delete.getElement().setAttribute("aria-label", "Delete " + d.getName());
        delete.setTooltipText("Delete donor");

        Div box = new Div(toggle, edit, delete);
        box.addClassName("row-actions");
        return box;
    }

    /** Reloads from MongoDB using the filters (sorted A-Z: original sortDonors). */
    private void refresh() {
        String group = ALL.equals(groupFilter.getValue()) ? null : groupFilter.getValue();
        Boolean available = switch (availabilityFilter.getValue() == null ? ALL : availabilityFilter.getValue()) {
            case "Available" -> Boolean.TRUE;
            case "Not Available" -> Boolean.FALSE;
            default -> null;
        };
        List<Donor> donors = donorService.filterDonors(searchField.getValue(), group, available);
        grid.setItems(donors);

        // Original displayAllDonors() summary lines.
        totals.setText("Total Donors: " + donorService.totalDonors()
                + "  ·  Available Donors: " + donorService.availableDonors()
                + (donors.size() != donorService.totalDonors() ? "  ·  Showing " + donors.size() : ""));

        emptyBox.removeAll();
        boolean empty = donors.isEmpty();
        grid.setVisible(!empty);
        if (empty) {
            emptyBox.add(donorService.noDonorRecords()
                    ? Ui.emptyState(VaadinIcon.USERS, "No donor records available.", "Add the first donor to get started.")
                    : Ui.emptyState(VaadinIcon.FILTER, "No donors match these filters.", "Try a different search or reset the filters."));
        }
    }

    // ---------- Edit (original updateDonorDetails) ----------

    private void openEditDialog(Donor original) {
        Donor d = donorService.findDonor(original.getId());
        if (d == null) {
            Ui.error("Donor not found!");
            refresh();
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit donor #" + d.getId());
        dialog.addClassName("pl-dialog");

        TextField name = new TextField("Full name");
        name.setValue(d.getName());
        name.setMaxLength(DonorValidator.MAX_TEXT_LENGTH);
        IntegerField age = new IntegerField("Age");
        age.setValue(d.getAge());
        age.setMin(DonorValidator.MIN_AGE);
        age.setMax(DonorValidator.MAX_AGE);
        Select<String> group = new Select<>();
        group.setLabel("Blood group");
        group.setItems(DonorValidator.BLOOD_GROUP_LIST);
        group.setValue(d.getBloodGroup());
        TextField location = new TextField("Location / area");
        location.setValue(d.getLocation());
        location.setMaxLength(DonorValidator.MAX_TEXT_LENGTH);
        TextField phone = new TextField("Phone number");
        phone.setValue(d.getPhone());
        phone.setMaxLength(10);
        phone.setAllowedCharPattern("[0-9]");

        Map<String, HasValidation> fields = Map.of("name", name, "age", age, "bloodGroup", group,
                "location", location, "phone", phone);

        FormLayout form = new FormLayout(name, age, group, location, phone);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("480px", 2));
        form.setColspan(name, 2);
        dialog.add(form);

        Button cancel = new Button("Cancel", e -> dialog.close());
        cancel.addClassName("btn-outline");
        Button save = new Button("Save changes", Ui.icon(VaadinIcon.CHECK), e -> {
            fields.values().forEach(f -> f.setInvalid(false));
            Donor changes = new Donor();
            changes.setName(name.getValue());
            changes.setAge(age.getValue() == null ? 0 : age.getValue());
            changes.setBloodGroup(group.getValue());
            changes.setLocation(location.getValue());
            changes.setPhone(phone.getValue());
            try {
                donorService.updateDonorDetails(d.getId(), changes);
                dialog.close();
                Ui.success("Donor details updated successfully!");
                refresh();
            } catch (ValidationException ex) {
                ex.getFieldErrors().forEach((field, msg) -> mark(fields, field, msg));
            } catch (DuplicateDonorException ex) {
                mark(fields, ex.getField(), ex.getMessage());
            } catch (DonorNotFoundException ex) {
                dialog.close();
                Ui.error("Donor not found!");
                refresh();
            }
        });
        save.addClassName("btn-primary");
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void mark(Map<String, HasValidation> fields, String field, String msg) {
        HasValidation f = fields.get(field);
        if (f != null) {
            f.setErrorMessage(msg);
            f.setInvalid(true);
        } else {
            Ui.error(msg);
        }
    }

    // ---------- Delete (original deleteDonor) ----------

    private void confirmDelete(Donor d) {
        ConfirmDialog confirm = new ConfirmDialog();
        confirm.setHeader("Delete " + d.getName() + "?");
        confirm.setText("Donor #" + d.getId() + " (" + d.getBloodGroup() + ", " + d.getLocation()
                + ") will be removed permanently, together with their login and contact requests. This cannot be undone.");
        confirm.setCancelable(true);
        confirm.setCancelText("Keep donor");
        confirm.setConfirmText("Delete donor");
        confirm.setConfirmButtonTheme("error primary");
        confirm.addConfirmListener(e -> {
            try {
                donorService.deleteDonor(d.getId());
                Ui.success("Donor deleted successfully!");
            } catch (DonorNotFoundException ex) {
                Ui.error("Donor not found!");
            }
            refresh();
        });
        confirm.open();
    }
}
