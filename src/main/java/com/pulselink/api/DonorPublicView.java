package com.pulselink.api;

import com.pulselink.model.Donor;

/**
 * What the public search shows. No phone number and no age:
 * people contact donors through a consent-based contact request instead.
 */
public record DonorPublicView(
        int id,
        String name,
        String bloodGroup,
        String location,
        boolean available,
        String availability,
        boolean acceptsContactRequests
) {
    public static DonorPublicView from(Donor d) {
        return new DonorPublicView(d.getId(), d.getName(), d.getBloodGroup(), d.getLocation(),
                d.isAvailable(), d.getAvailabilityLabel(), d.isConsentToContact());
    }
}
