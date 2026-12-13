package com.pulselink.service;

import com.pulselink.model.Donor;
import com.pulselink.repository.DonorRepository;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// ============================================================
// MEMBER 2 - Helper methods and input validation
// ------------------------------------------------------------
// The console program read values with Scanner and repeated the
// question until the input was valid. On the website the value
// arrives from a form or a JSON body, so each read...() method now
// checks a value and throws ValidationException instead of asking
// again. The rules and the messages are the original ones.
// ============================================================
@Component
public class DonorValidator {

    // Original: static String[] bloodGroups
    public static final String[] bloodGroups = {
            "A+", "A-", "B+", "B-",
            "AB+", "AB-", "O+", "O-"
    };

    public static final List<String> BLOOD_GROUP_LIST = Arrays.asList(bloodGroups);

    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 65;
    public static final int MAX_TEXT_LENGTH = 60;

    private final DonorRepository donorRepository;

    public DonorValidator(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    // Original readText(): the value must not be empty.
    public String readText(String field, String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException(field, "Input cannot be empty!");
        }
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new ValidationException(field, "Please keep this under " + MAX_TEXT_LENGTH + " characters.");
        }
        return trimmed;
    }

    // Original readInteger(): the value must be a whole number.
    public int readInteger(String field, String input) {
        try {
            return Integer.parseInt(input == null ? "" : input.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field, "Please enter a valid number!");
        }
    }

    // Original readBloodGroup(): upper-case it and compare with the 8 groups.
    public String readBloodGroup(String value) {
        String group = value == null ? "" : value.trim().toUpperCase();
        for (String bg : bloodGroups) {
            if (bg.equals(group)) {
                return group;
            }
        }
        throw new ValidationException("bloodGroup",
                "Invalid Blood Group! Valid groups: A+, A-, B+, B-, AB+, AB-, O+, O-");
    }

    // Original readAge(): 18 to 65 inclusive.
    public int readAge(Integer age) {
        if (age != null && age >= MIN_AGE && age <= MAX_AGE) {
            return age;
        }
        throw new ValidationException("age", "Age must be between 18 and 65!");
    }

    /**
     * Original readPhone(): exactly 10 digits and not already registered.
     * ownDonorId is the donor being edited (null when registering), so a
     * donor keeps their own number when updating - the same rule as the
     * "other != d" check in the original updateDonorDetails().
     */
    public String readPhone(String value, Integer ownDonorId) {
        String phone = value == null ? "" : value.trim();
        if (!phone.matches("[0-9]{10}")) {
            throw new ValidationException("phone", "Enter a valid 10-digit phone number!");
        }
        Optional<Donor> existing = donorRepository.findByPhone(phone);
        if (existing.isPresent() && (ownDonorId == null || existing.get().getId() != ownDonorId)) {
            throw new DuplicateDonorException("phone", "Phone number already registered!");
        }
        return phone;
    }

    // From the original registerDonor(): ID must be positive.
    public int readDonorId(Integer id) {
        if (id == null || id <= 0) {
            throw new ValidationException("id", "Donor ID must be positive!");
        }
        return id;
    }

    /**
     * Checks every field of a donor and returns a cleaned copy of the values
     * (trimmed text, upper-case blood group). All format problems are
     * reported together; duplicates are reported afterwards with HTTP 409.
     *
     * @param ownDonorId null for a new donor, otherwise the donor being edited
     */
    public Donor validateDonor(Donor input, Integer ownDonorId) {
        Map<String, String> errors = new LinkedHashMap<>();
        Donor clean = new Donor();

        if (ownDonorId == null) {
            collect(errors, () -> clean.setId(readDonorId(input.getId())));
        } else {
            clean.setId(ownDonorId);
        }
        collect(errors, () -> clean.setName(readText("name", input.getName())));
        collect(errors, () -> clean.setAge(readAge(input.getAge())));
        collect(errors, () -> clean.setBloodGroup(readBloodGroup(input.getBloodGroup())));
        collect(errors, () -> clean.setLocation(readText("location", input.getLocation())));

        String phone = input.getPhone() == null ? "" : input.getPhone().trim();
        if (!phone.matches("[0-9]{10}")) {
            errors.put("phone", "Enter a valid 10-digit phone number!");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        // Format is fine - now the uniqueness check (may throw 409).
        clean.setPhone(readPhone(phone, ownDonorId));
        clean.setAvailable(input.isAvailable());
        clean.setConsentToContact(input.isConsentToContact());
        return clean;
    }

    private void collect(Map<String, String> errors, Runnable check) {
        try {
            check.run();
        } catch (ValidationException e) {
            errors.putAll(e.getFieldErrors());
        }
    }
}
