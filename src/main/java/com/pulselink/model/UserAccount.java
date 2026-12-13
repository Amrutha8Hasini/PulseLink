package com.pulselink.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * A login account, stored in the "users" collection.
 * Passwords are stored only as BCrypt hashes.
 * A DONOR account is linked to exactly one donor record through donorId.
 */
@Document(collection = "users")
public class UserAccount {

    @Id
    private String id;

    // Usernames are stored in lower case and must be unique.
    @Indexed(unique = true)
    private String username;

    private String passwordHash;

    private Role role;

    // Only set for DONOR accounts. Unique and sparse: admins have no donor.
    @Indexed(unique = true, sparse = true)
    private Integer donorId;

    private Instant createdAt;

    public UserAccount() {
    }

    public UserAccount(String username, String passwordHash, Role role, Integer donorId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.donorId = donorId;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Integer getDonorId() { return donorId; }
    public void setDonorId(Integer donorId) { this.donorId = donorId; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
