package com.api.allomed.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.ResetUserToken;
import com.api.allomed.entities.User;

public interface ResetUserTokenRepository extends JpaRepository<ResetUserToken, Long> {

    Optional<ResetUserToken> findByTokenAndUser(String token, User user);

    Optional<ResetUserToken> findByUser(User user);
}
