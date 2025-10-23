package com.api.allomed.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.api.allomed.entities.FileProfile;

public interface FileProfileRepository extends JpaRepository<FileProfile, Long> {

    @Query(value = """
                (SELECT * FROM file_profile f
                WHERE f.user_id = :userId AND f.media = 'PROFILE_PICTURE'
                ORDER BY f.created_at DESC
                LIMIT 1)
                UNION
                (SELECT * FROM file_profile f
                WHERE f.user_id = :userId AND f.media = 'BANNER'
                ORDER BY f.created_at DESC
                LIMIT 1)
            """, nativeQuery = true)
    List<FileProfile> findByUser(Long userId);

    // Find roles updated after a specific timestamp
    List<FileProfile> findByUpdatedAtAfter(LocalDateTime lastSyncTime);

    // Find latest updated timestamp
    @Query("SELECT MAX(r.updatedAt) FROM Role r")
    Optional<LocalDateTime> findLatestUpdateTime();
}
