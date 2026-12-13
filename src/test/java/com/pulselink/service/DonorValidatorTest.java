package com.pulselink.service;

import com.pulselink.model.Donor;
import com.pulselink.repository.DonorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Checks the original Member 2 validation rules. */
class DonorValidatorTest {

    private DonorRepository repo;
    private DonorValidator validator;

    @BeforeEach
    void setUp() {
        repo = mock(DonorRepository.class);
        when(repo.findByPhone(anyString())).thenReturn(Optional.empty());
        validator = new DonorValidator(repo);
    }

    @Test
    void acceptsAllEightBloodGroupsCaseInsensitively() {
        for (String g : DonorValidator.bloodGroups) {
            assertEquals(g, validator.readBloodGroup(g.toLowerCase()));
        }
    }

    @Test
    void rejectsUnknownBloodGroup() {
        assertThrows(ValidationException.class, () -> validator.readBloodGroup("C+"));
        assertThrows(ValidationException.class, () -> validator.readBloodGroup(null));
    }

    @Test
    void ageMustBeBetween18And65() {
        assertEquals(18, validator.readAge(18));
        assertEquals(65, validator.readAge(65));
        assertThrows(ValidationException.class, () -> validator.readAge(17));
        assertThrows(ValidationException.class, () -> validator.readAge(66));
        assertThrows(ValidationException.class, () -> validator.readAge(null));
    }

    @Test
    void phoneMustBeExactlyTenDigits() {
        assertEquals("9876543210", validator.readPhone("9876543210", null));
        assertThrows(ValidationException.class, () -> validator.readPhone("98765", null));
        assertThrows(ValidationException.class, () -> validator.readPhone("98765432101", null));
        assertThrows(ValidationException.class, () -> validator.readPhone("98765abcde", null));
    }

    @Test
    void duplicatePhoneIsRejectedButOwnPhoneIsAllowed() {
        Donor existing = new Donor(5, "A", 30, "O+", "Gokulam", "9000000000");
        when(repo.findByPhone("9000000000")).thenReturn(Optional.of(existing));

        DuplicateDonorException e = assertThrows(DuplicateDonorException.class,
                () -> validator.readPhone("9000000000", null));
        assertEquals("Phone number already registered!", e.getMessage());

        // Same donor editing their record keeps their number (original "other != d").
        assertEquals("9000000000", validator.readPhone("9000000000", 5));
        assertThrows(DuplicateDonorException.class, () -> validator.readPhone("9000000000", 6));
    }

    @Test
    void textMustNotBeEmpty() {
        assertEquals("Gokulam", validator.readText("location", "  Gokulam "));
        assertThrows(ValidationException.class, () -> validator.readText("name", "   "));
    }

    @Test
    void donorIdMustBePositive() {
        assertThrows(ValidationException.class, () -> validator.readDonorId(0));
        assertThrows(ValidationException.class, () -> validator.readDonorId(-3));
        assertEquals(7, validator.readDonorId(7));
    }

    @Test
    void validateDonorReportsAllFieldErrorsTogether() {
        Donor bad = new Donor();
        bad.setId(0);
        bad.setName("");
        bad.setAge(10);
        bad.setBloodGroup("X");
        bad.setLocation("");
        bad.setPhone("123");
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateDonor(bad, null));
        assertTrue(e.getFieldErrors().keySet().containsAll(
                java.util.List.of("id", "name", "age", "bloodGroup", "location", "phone")));
    }
}
