package com.pulselink.service;

import com.pulselink.model.Donor;
import com.pulselink.repository.ContactRequestRepository;
import com.pulselink.repository.DonorRepository;
import com.pulselink.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Service logic for Members 3, 4, 5 and 6 (repository mocked). */
class DonorServiceTest {

    private DonorRepository repo;
    private UserAccountRepository users;
    private ContactRequestRepository requests;
    private DonorService service;

    @BeforeEach
    void setUp() {
        repo = mock(DonorRepository.class);
        users = mock(UserAccountRepository.class);
        requests = mock(ContactRequestRepository.class);
        when(repo.findByPhone(anyString())).thenReturn(Optional.empty());
        when(repo.insert(any(Donor.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.save(any(Donor.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new DonorService(repo, new DonorValidator(repo), users, requests);
    }

    private Donor donor(int id, String name, String group, String location, String phone, boolean available) {
        Donor d = new Donor(id, name, 30, group, location, phone);
        d.setAvailable(available);
        return d;
    }

    @Test
    void registerDonorSavesCleanedValues() {
        when(repo.findById(1)).thenReturn(Optional.empty());
        Donor input = donor(1, "  Asha  ", "ab+", " Gokulam ", "9123456780", true);
        Donor saved = service.registerDonor(input);
        assertEquals("Asha", saved.getName());
        assertEquals("AB+", saved.getBloodGroup());
        assertEquals("Gokulam", saved.getLocation());
    }

    @Test
    void registerDonorRejectsDuplicateId() {
        when(repo.findById(1)).thenReturn(Optional.of(donor(1, "X", "O+", "Hebbal", "9000000001", true)));
        DuplicateDonorException e = assertThrows(DuplicateDonorException.class,
                () -> service.registerDonor(donor(1, "Y", "O+", "Hebbal", "9000000002", true)));
        assertEquals("Donor ID already exists!", e.getMessage());
        verify(repo, never()).insert(any(Donor.class));
    }

    @Test
    void searchByBloodGroupAndLocationUsesExactGroupAndCaseInsensitiveLocation() {
        when(repo.findByBloodGroupAndLocationIgnoreCaseAndAvailableTrue("O+", "gokulam"))
                .thenReturn(List.of(donor(2, "Zara", "O+", "Gokulam", "9000000003", true),
                        donor(3, "aarav", "O+", "Gokulam", "9000000004", true)));
        List<Donor> found = service.searchByBloodGroupAndLocation("o+", " gokulam ");
        // Results sorted by name ignoring case (original comparator)
        assertEquals("aarav", found.get(0).getName());
        assertEquals(2, found.size());
    }

    @Test
    void searchByBloodGroupRejectsInvalidGroup() {
        assertThrows(ValidationException.class, () -> service.searchByBloodGroup("Z"));
    }

    @Test
    void sortDonorsIsAlphabeticalIgnoringCase() {
        when(repo.findAll()).thenReturn(List.of(
                donor(1, "meera", "O+", "A", "9000000005", true),
                donor(2, "Arjun", "O+", "A", "9000000006", true),
                donor(3, "Bhavya", "O+", "A", "9000000007", true)));
        List<String> names = service.sortDonors().stream().map(Donor::getName).toList();
        assertEquals(List.of("Arjun", "Bhavya", "meera"), names);
    }

    @Test
    void updateAvailabilityChangesFlag() {
        Donor d = donor(4, "Ravi", "B+", "Hebbal", "9000000008", true);
        when(repo.findById(4)).thenReturn(Optional.of(d));
        Donor updated = service.updateAvailability(4, false);
        assertFalse(updated.isAvailable());
        assertEquals("Not Available", updated.getAvailabilityLabel());
    }

    @Test
    void updateDonorDetailsKeepsIdAndAvailability() {
        Donor d = donor(5, "Old", "A+", "Hebbal", "9000000009", false);
        when(repo.findById(5)).thenReturn(Optional.of(d));
        Donor changes = donor(999, "New Name", "b-", "Bogadi", "9000000010", true);
        Donor saved = service.updateDonorDetails(5, changes);
        assertEquals(5, saved.getId());
        assertEquals("New Name", saved.getName());
        assertEquals("B-", saved.getBloodGroup());
        assertFalse(saved.isAvailable());
    }

    @Test
    void deleteDonorRemovesAccountAndRequests() {
        Donor d = donor(6, "Gone", "O-", "Hebbal", "9000000011", true);
        when(repo.findById(6)).thenReturn(Optional.of(d));
        service.deleteDonor(6);
        verify(repo).delete(d);
        verify(users).deleteByDonorId(6);
        verify(requests).deleteByDonorId(6);
    }

    @Test
    void findDonorReturnsNullWhenMissingAndGetDonorThrows() {
        when(repo.findById(77)).thenReturn(Optional.empty());
        assertNull(service.findDonor(77));
        assertThrows(DonorNotFoundException.class, () -> service.getDonor(77));
    }
}
