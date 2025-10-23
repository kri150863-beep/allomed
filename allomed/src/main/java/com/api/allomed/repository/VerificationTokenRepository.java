package com.api.allomed.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.User;
import com.api.allomed.entities.VerificationToken;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    
    VerificationToken findByToken(String token);

    Optional<VerificationToken> findByUser(User user);
}
