package com.pulselink.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/**
 * Small helpers that build the recurring PulseLink UI pieces
 * (badges, page headers, empty states, notifications).
 * The look itself is defined in frontend/themes/pulselink/styles.css.
 */
public final class Ui {

    private Ui() {
    }

    /** Green "Available" / red "Not Available" pill. */
    public static Span availabilityBadge(boolean available) {
        Span badge = new Span(available ? "Available" : "Not Available");
        badge.addClassNames("status-pill", available ? "status-available" : "status-unavailable");
        return badge;
    }

    /** Wine-coloured blood group chip, e.g. "O+". */
    public static Span bloodBadge(String group) {
        Span badge = new Span(group);
        badge.addClassName("blood-badge");
        return badge;
    }

    /** Round avatar with the donor's initials. */
    public static Span avatar(String name) {
        String initials = "?";
        if (name != null && !name.isBlank()) {
            String[] parts = name.trim().split("\\s+");
            initials = parts[0].substring(0, 1);
            if (parts.length > 1) {
                initials += parts[parts.length - 1].substring(0, 1);
            }
        }
        Span avatar = new Span(initials.toUpperCase());
        avatar.addClassName("avatar");
        return avatar;
    }

    /** Page title block used at the top of every inner page. */
    public static Div pageHeader(String eyebrow, String title, String subtitle) {
        Span eye = new Span(eyebrow);
        eye.addClassName("eyebrow");
        H1 h1 = new H1(title);
        h1.addClassName("page-title");
        Paragraph p = new Paragraph(subtitle);
        p.addClassName("page-subtitle");
        Div header = new Div(eye, h1, p);
        header.addClassName("page-header");
        return header;
    }

    /** Friendly "nothing here" message with an icon. */
    public static Div emptyState(VaadinIcon icon, String title, String text, Component... actions) {
        Icon i = icon.create();
        i.addClassName("empty-icon");
        H3 h = new H3(title);
        Paragraph p = new Paragraph(text);
        Div actionRow = new Div(actions);
        actionRow.addClassName("empty-actions");
        Div box = new Div(i, h, p, actionRow);
        box.addClassName("empty-state");
        return box;
    }

    /** Small inline icon + text, e.g. location. */
    public static Span iconText(VaadinIcon icon, String text) {
        Icon i = icon.create();
        i.addClassName("inline-icon");
        Span s = new Span(i, new Text(text));
        s.addClassName("icon-text");
        return s;
    }

    public static Icon icon(VaadinIcon icon) {
        Icon i = icon.create();
        i.addClassName("btn-icon");
        return i;
    }

    public static void success(String message) {
        Notification n = Notification.show(message, 3500, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public static void error(String message) {
        Notification n = Notification.show(message, 5000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /** Coloured message box shown inside a page (success / error / info). */
    public static Div alert(String kind, VaadinIcon icon, String title, String text) {
        Icon i = icon.create();
        i.addClassName("alert-icon");
        Span t = new Span(title);
        t.addClassName("alert-title");
        Span body = new Span(text);
        body.addClassName("alert-text");
        Div textBox = new Div(t, body);
        Div alert = new Div(i, textBox);
        alert.addClassNames("alert", "alert-" + kind);
        return alert;
    }
}
