package com.pulselink.views;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Login page for administrators and registered donors.
 * The form posts to Spring Security's /login endpoint (with Vaadin's
 * CSRF token); wrong credentials come back as ?error.
 */
@Route(value = "login", layout = MainLayout.class)
@PageTitle("Log in | PulseLink")
@AnonymousAllowed
public class LoginView extends Div implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        addClassNames("page", "login-page");

        LoginI18n i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Log in to PulseLink");
        i18n.getForm().setUsername("Username");
        i18n.getForm().setSubmit("Log in");
        i18n.getErrorMessage().setTitle("Incorrect username or password");
        i18n.getErrorMessage().setMessage("Check your username and password and try again. "
                + "Usernames are not case-sensitive; passwords are.");
        i18n.setAdditionalInformation(null);
        login.setI18n(i18n);
        login.setForgotPasswordButtonVisible(false);
        login.setAction("login");

        Span eyebrow = new Span("Welcome back");
        eyebrow.addClassName("eyebrow");
        Paragraph intro = new Paragraph("Donors log in to update their availability and see contact requests. "
                + "Administrators log in to manage donor records.");
        intro.addClassName("login-intro");

        Paragraph register = new Paragraph(new Text("Not registered yet? "),
                new RouterLink("Register as a donor", RegisterDonorView.class));
        register.addClassName("login-register");

        Div card = new Div(eyebrow, intro, login, register);
        card.addClassNames("card", "login-card");
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
