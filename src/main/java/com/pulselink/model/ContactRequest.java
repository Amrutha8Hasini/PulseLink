package com.pulselink.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Consent-based contact: someone who needs blood leaves their own name,
 * phone and a short message. The donor sees it on "My Availability" and
 * decides whether to call back. The donor's own number is never revealed.
 */
@Document(collection = "contact_requests")
public class ContactRequest {

    @Id
    private String id;

    @Indexed
    private int donorId;

    private String requesterName;

    private String requesterPhone;

    private String hospital;

    private String message;

    private Instant createdAt;

    public ContactRequest() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getRequesterPhone() { return requesterPhone; }
    public void setRequesterPhone(String requesterPhone) { this.requesterPhone = requesterPhone; }

    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
