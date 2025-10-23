package com.api.allomed.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.api.allomed.entities.Speciality;
import com.api.allomed.enums.SpecialityEnum;

public interface SpecialityRepository extends JpaRepository<Speciality, Long> {

    boolean existsByName(SpecialityEnum name);

    Optional<Speciality> findByName(SpecialityEnum name);

    // Find roles updated after a specific timestamp
    List<Speciality> findByUpdatedAtAfter(LocalDateTime lastSyncTime);

    // Find latest updated timestamp
    @Query("SELECT MAX(r.updatedAt) FROM Role r")
    Optional<LocalDateTime> findLatestUpdateTime();
}
