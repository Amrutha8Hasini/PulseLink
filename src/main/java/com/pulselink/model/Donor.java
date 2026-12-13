package com.pulselink.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

// ============================================================
// MEMBER 1 - Donor class, constructor and display
// ------------------------------------------------------------
// Same attributes as the original console program:
//   id, name, age, bloodGroup, location, phone, available
// The class is now a MongoDB document in the "donors" collection.
// The donor ID is stored as MongoDB's _id, so it is unique by design.
// ============================================================
@Document(collection = "donors")
@CompoundIndex(name = "search_idx", def = "{'bloodGroup': 1, 'available': 1, 'location': 1}")
public class Donor {

    @Id
    private int id;

    private String name;

    private int age;

    @Indexed
    private String bloodGroup;

    private String location;

    // Unique index: two donors can never share a phone number.
    @Indexed(unique = true)
    private String phone;

    private boolean available;

    // New for the website: the donor agreed to be listed and to receive
    // contact requests through PulseLink (their phone is never shown publicly).
    private boolean consentToContact;

    private Instant registeredAt;

    private Instant updatedAt;

    /** Empty constructor needed by Spring Data and Jackson. */
    public Donor() {
    }

    /**
     * Original Member 1 constructor. Like the console program,
     * a newly registered donor starts as available.
     */
    public Donor(int id, String name, int age, String bloodGroup,
                 String location, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.phone = phone;
        this.available = true;
    }

    /**
     * Original display() method. The console version printed the donor;
     * the web version returns the same text so it can be logged or shown.
     */
    public String display() {
        return "\n----------------------------"
                + "\nDonor ID     : " + id
                + "\nName         : " + name
                + "\nAge          : " + age
                + "\nBlood Group  : " + bloodGroup
                + "\nLocation     : " + location
                + "\nPhone        : " + phone
                + "\nAvailability : " + getAvailabilityLabel()
                + "\n----------------------------";
    }

    /** Same wording as the original program. */
    public String getAvailabilityLabel() {
        return available ? "Available" : "Not Available";
    }

    /** Phone with only the last four digits visible, e.g. ******1001. */
    public String getMaskedPhone() {
        if (phone == null || phone.length() < 4) {
            return "**********";
        }
        return "******" + phone.substring(phone.length() - 4);
    }

    // ---------- getters and setters ----------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public boolean isConsentToContact() { return consentToContact; }
    public void setConsentToContact(boolean consentToContact) { this.consentToContact = consentToContact; }

    public Instant getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Instant registeredAt) { this.registeredAt = registeredAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Donor{id=" + id + ", name='" + name + "', bloodGroup='" + bloodGroup
                + "', location='" + location + "', available=" + available + "}";
    }
}
