package com.pulselink.service;

/** Original message: "Donor not found!" (HTTP 404 in the REST API). */
public class DonorNotFoundException extends RuntimeException {

    public DonorNotFoundException(int id) {
        super("Donor not found! (ID " + id + ")");
    }
}
