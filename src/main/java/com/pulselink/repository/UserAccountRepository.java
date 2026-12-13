package com.pulselink.repository;

import com.pulselink.model.UserAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserAccountRepository extends MongoRepository<UserAccount, String> {

    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findByDonorId(Integer donorId);

    boolean existsByUsername(String username);

    void deleteByDonorId(Integer donorId);
}
