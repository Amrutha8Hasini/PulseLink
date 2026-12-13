package com.pulselink.security;

import com.pulselink.model.Role;
import com.pulselink.model.UserAccount;
import com.pulselink.service.AccountService;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Who is logged in to the website right now (used by the Vaadin views).
 */
@Component
public class CurrentUser {

    private final AuthenticationContext authenticationContext;
    private final AccountService accountService;

    public CurrentUser(AuthenticationContext authenticationContext, AccountService accountService) {
        this.authenticationContext = authenticationContext;
        this.accountService = accountService;
    }

    public Optional<UserAccount> get() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class)
                .flatMap(u -> accountService.findAccount(u.getUsername()));
    }

    public boolean isLoggedIn() {
        return authenticationContext.isAuthenticated();
    }

    public boolean isAdmin() {
        return get().map(a -> a.getRole() == Role.ADMIN).orElse(false);
    }

    public Optional<Integer> donorId() {
        return get().map(UserAccount::getDonorId);
    }

    public void logout() {
        authenticationContext.logout();
    }
}
