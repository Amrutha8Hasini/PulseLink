package com.pulselink.api;

import com.pulselink.model.Donor;

import java.time.Instant;

/** Full donor record. Only returned to administrators and to the donor themself. */
public record DonorResponse(
        int id,
        String name,
        int age,
        String bloodGroup,
        String location,
        String phone,
        boolean available,
        String availability,
        boolean consentToContact,
        Instant registeredAt,
        Instant updatedAt
) {
    public static DonorResponse from(Donor d) {
        return new DonorResponse(d.getId(), d.getName(), d.getAge(), d.getBloodGroup(),
                d.getLocation(), d.getPhone(), d.isAvailable(), d.getAvailabilityLabel(),
                d.isConsentToContact(), d.getRegisteredAt(), d.getUpdatedAt());
    }
}
