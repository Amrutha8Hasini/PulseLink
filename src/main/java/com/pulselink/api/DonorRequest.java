package com.pulselink.api;

import com.pulselink.model.Donor;

/**
 * JSON body for POST /api/donors and PUT /api/donors/{id}.
 * username/password are optional and only used by POST to create a donor login.
 */
public record DonorRequest(
        Integer id,
        String name,
        Integer age,
        String bloodGroup,
        String location,
        String phone,
        Boolean available,
        Boolean consentToContact,
        String username,
        String password
) {

    /** Copies the donor fields into a Donor (validation happens in the service). */
    public Donor toDonor() {
        Donor d = new Donor();
        d.setId(id == null ? 0 : id);
        d.setName(name);
        d.setAge(age == null ? 0 : age);
        d.setBloodGroup(bloodGroup);
        d.setLocation(location);
        d.setPhone(phone);
        d.setAvailable(available == null || available); // original: new donors start available
        d.setConsentToContact(Boolean.TRUE.equals(consentToContact));
        return d;
    }
}
