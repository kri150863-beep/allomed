package com.api.allomed.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.api.allomed.entities.Role;
import com.api.allomed.enums.RoleEnum;

public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByName(RoleEnum name);

    Optional<Role> findByName(RoleEnum name);

    @Query("SELECT r FROM Role r WHERE r.name <> 'ADMIN'")
    List<Role> findAllExceptAdmin();

    // Find roles updated after a specific timestamp
    List<Role> findByUpdatedAtAfter(LocalDateTime lastSyncTime);

    // Find latest updated timestamp
    @Query("SELECT MAX(r.updatedAt) FROM Role r")
    Optional<LocalDateTime> findLatestUpdateTime();
}
