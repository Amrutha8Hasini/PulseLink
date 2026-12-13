package com.pulselink.service;

import com.pulselink.model.Donor;
import com.pulselink.repository.ContactRequestRepository;
import com.pulselink.repository.DonorRepository;
import com.pulselink.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * All donor business logic. Both the Vaadin pages and the REST API call
 * this class, so the rules are written once.
 *
 * Method names follow the original console program (BloodDonorFinder.java).
 */
@Service
public class DonorService {

    private static final Logger log = LoggerFactory.getLogger(DonorService.class);

    private final DonorRepository donorRepository;
    private final DonorValidator validator;
    private final UserAccountRepository userAccountRepository;
    private final ContactRequestRepository contactRequestRepository;

    public DonorService(DonorRepository donorRepository,
                        DonorValidator validator,
                        UserAccountRepository userAccountRepository,
                        ContactRequestRepository contactRequestRepository) {
        this.donorRepository = donorRepository;
        this.validator = validator;
        this.userAccountRepository = userAccountRepository;
        this.contactRequestRepository = contactRequestRepository;
    }

    // ============================================================
    // MEMBER 2 - Donor lookup
    // ============================================================

    /** Original findDonor(int id): returns the donor or null. */
    public Donor findDonor(int id) {
        return donorRepository.findById(id).orElse(null);
    }

    /** Same lookup, but throws "Donor not found!" (used by the API). */
    public Donor getDonor(int id) {
        Donor d = findDonor(id);
        if (d == null) {
            throw new DonorNotFoundException(id);
        }
        return d;
    }

    // ============================================================
    // MEMBER 3 - Donor registration
    // ============================================================

    /**
     * Original registerDonor(): checks the ID is positive and unique,
     * validates every field, creates the donor (available by default
     * unless the form says otherwise) and stores it.
     */
    public Donor registerDonor(Donor input) {
        Donor clean = validator.validateDonor(input, null);

        if (findDonor(clean.getId()) != null) {
            throw new DuplicateDonorException("id", "Donor ID already exists!");
        }

        // Original constructor (Member 1) - starts as available.
        Donor d = new Donor(clean.getId(), clean.getName(), clean.getAge(),
                clean.getBloodGroup(), clean.getLocation(), clean.getPhone());
        d.setAvailable(input.isAvailable());
        d.setConsentToContact(input.isConsentToContact());
        d.setRegisteredAt(Instant.now());
        d.setUpdatedAt(d.getRegisteredAt());

        try {
            // insert() (not save()) so MongoDB refuses an existing _id.
            Donor saved = donorRepository.insert(d);
            log.info("Donor registered successfully! {}", saved);
            return saved;
        } catch (DuplicateKeyException e) {
            // Two people submitted the same ID or phone at the same moment.
            throw duplicateFrom(e);
        }
    }

    /** Is this donor ID already taken? Used by the registration form. */
    public boolean donorIdExists(int id) {
        return donorRepository.existsById(id);
    }

    /** Is this phone already registered? Used by the registration form. */
    public boolean phoneExists(String phone) {
        return phone != null && donorRepository.existsByPhone(phone.trim());
    }

    /** Smallest free ID suggestion for the form (highest ID + 1). */
    public int suggestNextDonorId() {
        return donorRepository.findAll().stream()
                .mapToInt(Donor::getId)
                .max()
                .orElse(100) + 1;
    }

    // ============================================================
    // MEMBER 4 - DONOR SEARCH
    // ============================================================

    /**
     * Original searchByBloodGroupAndLocation():
     * exact blood group, case-insensitive location, available donors only.
     */
    public List<Donor> searchByBloodGroupAndLocation(String group, String location) {
        String bg = validator.readBloodGroup(group);
        String loc = validator.readText("location", location);
        return donorRepository.findByBloodGroupAndLocationIgnoreCaseAndAvailableTrue(bg, loc)
                .stream()
                .sorted(byName())
                .toList();
    }

    /**
     * Original searchByBloodGroup():
     * exact blood group, any location, available donors only.
     */
    public List<Donor> searchByBloodGroup(String group) {
        String bg = validator.readBloodGroup(group);
        return donorRepository.findByBloodGroupAndAvailableTrue(bg)
                .stream()
                .sorted(byName())
                .toList();
    }

    /** True when no donor records exist at all ("No donor records available."). */
    public boolean noDonorRecords() {
        return donorRepository.count() == 0;
    }

    /** All distinct locations, for search suggestions. */
    public List<String> knownLocations() {
        return donorRepository.findAll().stream()
                .map(Donor::getLocation)
                .filter(l -> l != null && !l.isBlank())
                .map(String::trim)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    // ============================================================
    // MEMBER 5 - Availability and donor management
    // ============================================================

    /** Original updateAvailability(): choice 1 = available, 2 = not available. */
    public Donor updateAvailability(int id, boolean available) {
        Donor d = getDonor(id);
        d.setAvailable(available);
        d.setUpdatedAt(Instant.now());
        log.info("Availability updated successfully! Donor {} -> {}", id, d.getAvailabilityLabel());
        return donorRepository.save(d);
    }

    /** Original displayAllDonors(): every donor, in stored order. */
    public List<Donor> displayAllDonors() {
        return donorRepository.findAll();
    }

    /** "Total Donors" line of displayAllDonors(). */
    public long totalDonors() {
        return donorRepository.count();
    }

    /** "Available Donors" line of displayAllDonors(). */
    public long availableDonors() {
        return donorRepository.countByAvailableTrue();
    }

    /**
     * Original updateDonorDetails(): name, age, blood group, location and
     * phone can be changed. The ID cannot change. The phone may stay the
     * same, but cannot belong to a different donor.
     */
    public Donor updateDonorDetails(int id, Donor changes) {
        Donor d = getDonor(id);
        changes.setAvailable(d.isAvailable());
        Donor clean = validator.validateDonor(changes, id);

        d.setName(clean.getName());
        d.setAge(clean.getAge());
        d.setBloodGroup(clean.getBloodGroup());
        d.setLocation(clean.getLocation());
        d.setPhone(clean.getPhone());
        d.setUpdatedAt(Instant.now());

        try {
            Donor saved = donorRepository.save(d);
            log.info("Donor details updated successfully! Donor {}", id);
            return saved;
        } catch (DuplicateKeyException e) {
            throw duplicateFrom(e);
        }
    }

    /**
     * Original deleteDonor(). Also removes the donor's login account and
     * any contact requests, so no personal data is left behind.
     */
    public void deleteDonor(int id) {
        Donor d = getDonor(id);
        donorRepository.delete(d);
        userAccountRepository.deleteByDonorId(id);
        contactRequestRepository.deleteByDonorId(id);
        log.info("Donor deleted successfully! Donor {}", id);
    }

    // ============================================================
    // MEMBER 6 - Sorting
    // ============================================================

    /** Original sortDonors(): alphabetical by name, ignoring case. */
    public List<Donor> sortDonors() {
        List<Donor> donors = new ArrayList<>(donorRepository.findAll());
        donors.sort(byName());
        return donors;
    }

    /** Same comparator as the original: d -> d.name.toLowerCase() */
    public static Comparator<Donor> byName() {
        return Comparator.comparing(d -> d.getName() == null ? "" : d.getName().toLowerCase());
    }

    /** Admin filter used by the Manage Donors page and GET /api/donors?q=. */
    public List<Donor> filterDonors(String text, String bloodGroup, Boolean available) {
        String q = text == null ? "" : text.trim().toLowerCase();
        return sortDonors().stream()
                .filter(d -> q.isEmpty()
                        || d.getName().toLowerCase().contains(q)
                        || d.getLocation().toLowerCase().contains(q)
                        || String.valueOf(d.getId()).equals(q)
                        || d.getPhone().contains(q))
                .filter(d -> bloodGroup == null || bloodGroup.isBlank() || bloodGroup.equals(d.getBloodGroup()))
                .filter(d -> available == null || d.isAvailable() == available)
                .toList();
    }

    public Optional<Donor> findByPhone(String phone) {
        return donorRepository.findByPhone(phone);
    }

    // Turns a MongoDB duplicate key error into the original message.
    private DuplicateDonorException duplicateFrom(DuplicateKeyException e) {
        String msg = String.valueOf(e.getMessage());
        if (msg.contains("phone")) {
            return new DuplicateDonorException("phone", "Phone number already registered!");
        }
        return new DuplicateDonorException("id", "Donor ID already exists!");
    }
}
