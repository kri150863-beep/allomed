package com.api.allomed.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.api.allomed.entities.FileUser;

import jakarta.transaction.Transactional;

@Repository
public interface FileUserRepository extends JpaRepository<FileUser, Long> {

    Optional<FileUser> findByPathAndUserIdAndDeletedAtIsNull(String path, Long userId);

    List<FileUser> findByPathStartingWithAndUserIdAndDeletedAtIsNull(String path, Long userId);

    Optional<FileUser> findByUserIdAndPathAndDeletedAtIsNull(Long userId, String path);

    Optional<FileUser> findByUserIdAndPath(Long userId, String path);

    @Query("SELECT SUM(f.size) FROM FileUser f WHERE f.user.id = :userId AND f.type <> 'folder' AND f.deletedAt IS NULL")
    Long getTotalSizeByUserId(@Param("userId") Long userId);

    List<FileUser> findAllByUserIdAndPathStartingWith(Long userId, String path);

    @Query("SELECT f FROM FileUser f WHERE f.user.id = :userId AND f.isDirectory = false AND f.isStarred = true AND f.deletedAt IS NULL")
    Page<FileUser> getStarredByUserId(@Param("userId") Long userId, Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE FileUser f SET f.deletedAt = CURRENT_TIMESTAMP WHERE f.id = :id")
    void softDeleteFileById(@Param("id") Long id);

    List<FileUser> findByPathStartingWithAndUserIdAndDeletedAtIsNotNull(String path, Long userId);

    Page<FileUser> findByUserIdAndDeletedAtIsNotNullAndIsDirectoryFalse(Long userId, Pageable pageable);
}
