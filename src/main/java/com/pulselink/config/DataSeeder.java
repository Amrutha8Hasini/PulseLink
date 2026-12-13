package com.pulselink.config;

import com.pulselink.model.Donor;
import com.pulselink.model.Role;
import com.pulselink.repository.DonorRepository;
import com.pulselink.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Runs once at startup:
 *  1. Creates the administrator account (credentials come from environment
 *     variables; nothing real is stored in the repository).
 *  2. If the donor collection is empty and demo data is enabled, inserts
 *     fictional demonstration donors (same Mysuru names as the original
 *     PulseLink.html) and a demo login for each of them.
 *
 * Data is only inserted into an empty database, so restarts never
 * overwrite real changes.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    // Fictional demonstration donors: name, age, blood group, area, phone, available
    private static final Object[][] DEMO_DONORS = {
            {"Aarav Kulkarni", 26, "O+", "Gokulam", "9800001001", true},
            {"Sneha Deshpande", 24, "A+", "Vijayanagar", "9800001002", true},
            {"Rohan Gowda", 29, "B+", "Saraswathipuram", "9800001003", false},
            {"Meghana Hegde", 22, "O-", "Kuvempunagar", "9800001004", true},
            {"Karthik Nayak", 33, "AB+", "Jayalakshmipuram", "9800001005", false},
            {"Divya Urs", 27, "A-", "JP Nagar", "9800001006", true},
            {"Pranav Shetty", 31, "B-", "Hebbal", "9800001007", true},
            {"Nithya Ramesh", 25, "AB-", "Nazarbad", "9800001008", false},
            {"Darshan Raj", 28, "O+", "Yadavagiri", "9800001009", true},
            {"Anjali Bhat", 30, "B+", "Bogadi", "9800001010", true},
            {"Vikram Acharya", 35, "A+", "Siddhartha Layout", "9800001011", false},
            {"Kavya Murthy", 23, "O+", "Bannimantap", "9800001012", false},
            {"Siddharth Rao", 27, "AB+", "Lakshmipuram", "9800001013", true},
            {"Pooja Kashyap", 29, "A+", "Vontikoppal", "9800001014", true},
            {"Harish Kumar", 38, "O-", "Chamundipuram", "9800001015", false},
            {"Keerthi Prasad", 21, "B+", "Dattagalli", "9800001016", true},
            {"Nikhil Jois", 32, "B-", "Metagalli", "9800001017", false},
            {"Rakshitha Shetty", 26, "A-", "Rajarajeshwari Nagar", "9800001018", true},
            {"Tejas Gowda", 34, "O+", "Vijayanagar", "9800001019", true},
            {"Shruthi Iyer", 25, "A+", "Gokulam", "9800001020", true},
    };

    private final DonorRepository donorRepository;
    private final AccountService accountService;

    @Value("${pulselink.admin.username:admin}")
    private String adminUsername;

    @Value("${pulselink.admin.password:}")
    private String adminPassword;

    @Value("${pulselink.demo.enabled:true}")
    private boolean demoEnabled;

    @Value("${pulselink.demo.donor-password:}")
    private String demoDonorPassword;

    public DataSeeder(DonorRepository donorRepository, AccountService accountService) {
        this.donorRepository = donorRepository;
        this.accountService = accountService;
    }

    @Override
    public void run(ApplicationArguments args) {
        createAdmin();
        if (demoEnabled) {
            seedDemoDonors();
        }
    }

    private void createAdmin() {
        String password = adminPassword;
        if (password == null || password.isBlank()) {
            if (accountService.findAccount(adminUsername).isPresent()) {
                return; // already created on an earlier start
            }
            password = randomPassword();
            log.warn("PULSELINK_ADMIN_PASSWORD is not set. Generated a one-time admin password for '{}': {}",
                    adminUsername, password);
        }
        accountService.ensureAccount(adminUsername, password, Role.ADMIN, null);
    }

    private void seedDemoDonors() {
        if (donorRepository.count() > 0) {
            log.info("Donor collection already has {} records - demo data not inserted.", donorRepository.count());
            return;
        }
        Instant now = Instant.now();
        int id = 101;
        for (Object[] row : DEMO_DONORS) {
            Donor d = new Donor(id, (String) row[0], (Integer) row[1], (String) row[2], (String) row[3], (String) row[4]);
            d.setAvailable((Boolean) row[5]);
            d.setConsentToContact(true);
            d.setRegisteredAt(now.minus(DEMO_DONORS.length - (id - 101), ChronoUnit.DAYS));
            d.setUpdatedAt(d.getRegisteredAt());
            donorRepository.insert(d);

            if (demoDonorPassword != null && !demoDonorPassword.isBlank()) {
                // Demo login = first name in lower case, e.g. "aarav"
                String username = ((String) row[0]).split(" ")[0].toLowerCase(Locale.ROOT);
                accountService.ensureAccount(username, demoDonorPassword, Role.DONOR, id);
            }
            id++;
        }
        log.info("Inserted {} fictional demonstration donors.", DEMO_DONORS.length);
    }

    private static String randomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 14; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
