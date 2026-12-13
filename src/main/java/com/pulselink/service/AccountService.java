package com.pulselink.service;

import com.pulselink.model.Donor;
import com.pulselink.model.Role;
import com.pulselink.model.UserAccount;
import com.pulselink.repository.DonorRepository;
import com.pulselink.repository.UserAccountRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Login accounts: donor self-registration (donor record + account together),
 * admin bootstrap, and loading users for Spring Security.
 */
@Service
public class AccountService implements UserDetailsService {

    public static final int MIN_PASSWORD_LENGTH = 8;

    private final UserAccountRepository userAccountRepository;
    private final DonorRepository donorRepository;
    private final DonorService donorService;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserAccountRepository userAccountRepository,
                          DonorRepository donorRepository,
                          DonorService donorService,
                          PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.donorRepository = donorRepository;
        this.donorService = donorService;
        this.passwordEncoder = passwordEncoder;
    }

    /** Used by Spring Security at login. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount account = userAccountRepository.findByUsername(normalize(username))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
        return User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .build();
    }

    public Optional<UserAccount> findAccount(String username) {
        return userAccountRepository.findByUsername(normalize(username));
    }

    public Optional<UserAccount> findAccountForDonor(int donorId) {
        return userAccountRepository.findByDonorId(donorId);
    }

    /**
     * Registration page: checks the account fields, then registers the donor
     * through DonorService.registerDonor() (Member 3) and links the account.
     */
    public Donor registerDonorWithAccount(Donor donor, String username, String password) {
        String user = checkAccountFields(username, password);

        Donor saved = donorService.registerDonor(donor);
        try {
            userAccountRepository.insert(new UserAccount(user, passwordEncoder.encode(password), Role.DONOR, saved.getId()));
        } catch (DuplicateKeyException e) {
            // Someone took the username a moment ago - undo the donor insert.
            donorRepository.deleteById(saved.getId());
            throw new DuplicateDonorException("username", "This username is already taken.");
        }
        return saved;
    }

    /** Validates username/password format and that the username is free. */
    public String checkAccountFields(String username, String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        String user = normalize(username);
        if (!user.matches("[a-z0-9._-]{3,30}")) {
            errors.put("username", "Use 3-30 letters, numbers, dots, dashes or underscores.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            errors.put("password", "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (userAccountRepository.existsByUsername(user)) {
            throw new DuplicateDonorException("username", "This username is already taken.");
        }
        return user;
    }

    /** Creates (or keeps) an account; used for the admin and demo donors at startup. */
    public void ensureAccount(String username, String rawPassword, Role role, Integer donorId) {
        String user = normalize(username);
        if (user.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return;
        }
        if (userAccountRepository.existsByUsername(user)) {
            return;
        }
        if (donorId != null && userAccountRepository.findByDonorId(donorId).isPresent()) {
            return;
        }
        userAccountRepository.save(new UserAccount(user, passwordEncoder.encode(rawPassword), role, donorId));
    }

    public static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
