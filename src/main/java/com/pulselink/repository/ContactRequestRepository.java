package com.pulselink.repository;

import com.pulselink.model.ContactRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ContactRequestRepository extends MongoRepository<ContactRequest, String> {

    List<ContactRequest> findByDonorIdOrderByCreatedAtDesc(int donorId);

    long countByDonorId(int donorId);

    void deleteByDonorId(int donorId);
}
