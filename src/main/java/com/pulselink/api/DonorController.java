package com.pulselink.api;

import com.pulselink.model.Donor;
import com.pulselink.model.Role;
import com.pulselink.model.UserAccount;
import com.pulselink.service.AccountService;
import com.pulselink.service.DonorService;
import com.pulselink.service.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API for donors. Every method calls the same DonorService that the
 * website uses, so validation and business rules are identical.
 */
@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;
    private final AccountService accountService;

    public DonorController(DonorService donorService, AccountService accountService) {
        this.donorService = donorService;
        this.accountService = accountService;
    }

    /** POST /api/donors - register a donor (Member 3). Public; consent required. */
    @PostMapping
    public ResponseEntity<DonorResponse> registerDonor(@RequestBody DonorRequest request,
                                                       Authentication auth) {
        boolean admin = isAdmin(auth);
        if (!admin && !Boolean.TRUE.equals(request.consentToContact())) {
            throw new ValidationException("consentToContact",
                    "Consent is required: set consentToContact to true.");
        }

        Donor saved;
        boolean wantsAccount = request.username() != null && !request.username().isBlank();
        if (wantsAccount) {
            saved = accountService.registerDonorWithAccount(request.toDonor(), request.username(), request.password());
        } else {
            saved = donorService.registerDonor(request.toDonor());
        }

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(DonorResponse.from(saved));
    }

    /**
     * GET /api/donors - admins get every donor sorted by name (Member 5 + 6),
     * optionally filtered with q, bloodGroup and available.
     * A donor gets a list containing only their own record.
     */
    @GetMapping
    public List<DonorResponse> getDonors(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) String bloodGroup,
                                         @RequestParam(required = false) Boolean available,
                                         Authentication auth) {
        UserAccount account = account(auth);
        if (account.getRole() == Role.ADMIN) {
            String bg = (bloodGroup == null || bloodGroup.isBlank()) ? null : bloodGroup.trim().toUpperCase();
            return donorService.filterDonors(q, bg, available).stream().map(DonorResponse::from).toList();
        }
        Donor own = account.getDonorId() == null ? null : donorService.findDonor(account.getDonorId());
        return own == null ? List.of() : List.of(DonorResponse.from(own));
    }

    /**
     * GET /api/donors/search?bloodGroup=O%2B&location=Gokulam
     * With a location  -> searchByBloodGroupAndLocation() (Member 4)
     * Without location -> searchByBloodGroup() (Member 4)
     * Public. Returns available donors only, never phone numbers.
     * Note: "+" must be sent as %2B in a URL.
     */
    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String bloodGroup,
                                      @RequestParam(required = false) String location) {
        boolean withLocation = location != null && !location.isBlank();
        List<Donor> found = withLocation
                ? donorService.searchByBloodGroupAndLocation(bloodGroup, location)
                : donorService.searchByBloodGroup(bloodGroup);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("method", withLocation ? "searchByBloodGroupAndLocation" : "searchByBloodGroup");
        body.put("bloodGroup", bloodGroup.trim().toUpperCase());
        body.put("location", withLocation ? location.trim() : null);
        body.put("count", found.size());
        body.put("message", found.isEmpty() ? "No available donors found!" : found.size() + " available donor(s) found.");
        body.put("donors", found.stream().map(DonorPublicView::from).toList());
        return body;
    }

    /** GET /api/donors/{id} - admin or the donor themself (Member 2 findDonor). */
    @GetMapping("/{id}")
    public DonorResponse getDonor(@PathVariable int id, Authentication auth) {
        checkAdminOrOwner(auth, id);
        return DonorResponse.from(donorService.getDonor(id));
    }

    /** PUT /api/donors/{id} - update details (Member 5 updateDonorDetails). */
    @PutMapping("/{id}")
    public DonorResponse updateDonor(@PathVariable int id, @RequestBody DonorRequest request,
                                     Authentication auth) {
        checkAdminOrOwner(auth, id);
        if (request.id() != null && request.id() != id) {
            throw new ValidationException("id", "Donor ID cannot be changed.");
        }
        return DonorResponse.from(donorService.updateDonorDetails(id, request.toDonor()));
    }

    /** PATCH /api/donors/{id}/availability - body {"available": true|false} (Member 5). */
    @PatchMapping("/{id}/availability")
    public DonorResponse updateAvailability(@PathVariable int id, @RequestBody Map<String, Object> body,
                                            Authentication auth) {
        checkAdminOrOwner(auth, id);
        Object value = body == null ? null : body.get("available");
        if (!(value instanceof Boolean available)) {
            throw new ValidationException("available", "Send {\"available\": true} or {\"available\": false}.");
        }
        return DonorResponse.from(donorService.updateAvailability(id, available));
    }

    /** DELETE /api/donors/{id} - admin only (Member 5 deleteDonor). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable int id) {
        donorService.deleteDonor(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // ---------- helpers ----------

    private UserAccount account(Authentication auth) {
        if (auth == null) {
            throw new AccessDeniedException("Login required");
        }
        return accountService.findAccount(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Unknown account"));
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    /** Donor ownership check: donors may only touch their own record. */
    private void checkAdminOrOwner(Authentication auth, int donorId) {
        UserAccount account = account(auth);
        if (account.getRole() == Role.ADMIN) {
            return;
        }
        if (account.getDonorId() == null || account.getDonorId() != donorId) {
            throw new AccessDeniedException("You can only access your own donor record.");
        }
    }
}
