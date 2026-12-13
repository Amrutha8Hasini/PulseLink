package com.pulselink.repository;

import com.pulselink.model.Donor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * Replaces the original "static ArrayList<Donor> donors".
 * Spring Data builds the MongoDB queries from the method names.
 */
public interface DonorRepository extends MongoRepository<Donor, Integer> {

    // Member 4: blood group (exact) + location (case-insensitive) + available only
    List<Donor> findByBloodGroupAndLocationIgnoreCaseAndAvailableTrue(String bloodGroup, String location);

    // Member 4: blood group (exact) + available only, any location
    List<Donor> findByBloodGroupAndAvailableTrue(String bloodGroup);

    // Member 2: duplicate phone check
    Optional<Donor> findByPhone(String phone);

    boolean existsByPhone(String phone);

    long countByAvailableTrue();
}
