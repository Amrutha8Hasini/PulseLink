package com.pulselink.service;

import com.pulselink.model.ContactRequest;
import com.pulselink.model.Donor;
import com.pulselink.repository.ContactRequestRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consent-based contact. A person who needs blood leaves their details;
 * only the donor (and administrators) can read them. The donor's phone
 * number is never shown to the requester.
 */
@Service
public class ContactRequestService {

    private final ContactRequestRepository repository;
    private final DonorService donorService;

    public ContactRequestService(ContactRequestRepository repository, DonorService donorService) {
        this.repository = repository;
        this.donorService = donorService;
    }

    public ContactRequest sendRequest(int donorId, String requesterName, String requesterPhone,
                                      String hospital, String message) {
        Donor donor = donorService.getDonor(donorId);
        if (!donor.isAvailable() || !donor.isConsentToContact()) {
            throw new ValidationException("donor", "This donor is not accepting contact requests right now.");
        }

        Map<String, String> errors = new LinkedHashMap<>();
        String name = requesterName == null ? "" : requesterName.trim();
        String phone = requesterPhone == null ? "" : requesterPhone.trim();
        String hosp = hospital == null ? "" : hospital.trim();
        String msg = message == null ? "" : message.trim();
        if (name.isEmpty()) {
            errors.put("requesterName", "Input cannot be empty!");
        }
        if (!phone.matches("[0-9]{10}")) {
            errors.put("requesterPhone", "Enter a valid 10-digit phone number!");
        }
        if (hosp.isEmpty()) {
            errors.put("hospital", "Input cannot be empty!");
        }
        if (msg.length() > 300) {
            errors.put("message", "Please keep the message under 300 characters.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        ContactRequest request = new ContactRequest();
        request.setDonorId(donorId);
        request.setRequesterName(name);
        request.setRequesterPhone(phone);
        request.setHospital(hosp);
        request.setMessage(msg);
        request.setCreatedAt(Instant.now());
        return repository.save(request);
    }

    public List<ContactRequest> requestsForDonor(int donorId) {
        return repository.findByDonorIdOrderByCreatedAtDesc(donorId);
    }

    public void deleteRequest(String requestId, int donorId) {
        repository.findById(requestId)
                .filter(r -> r.getDonorId() == donorId)
                .ifPresent(repository::delete);
    }
}
