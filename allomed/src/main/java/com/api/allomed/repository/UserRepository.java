package com.api.allomed.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.allomed.entities.User;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.enums.SpecialityEnum;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  @Query("SELECT u FROM User u WHERE " +
      "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) " +
      "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) " +
      "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))) " +
      "AND (LOWER(u.address) LIKE LOWER(CONCAT('%', :location, '%')) " +
      "OR LOWER(u.city) LIKE LOWER(CONCAT('%', :location, '%')) " +
      "OR LOWER(u.area) LIKE LOWER(CONCAT('%', :location, '%')) " +
      "OR LOWER(u.state) LIKE LOWER(CONCAT('%', :location, '%'))) " +
      "AND LOWER(u.speciality.name) LIKE LOWER(CONCAT('%', :speciality, '%')) " +
      "AND u.role.name = 'DOCTOR'" +
      "AND u.enabled <> false " +
      "AND u.email <> :userEmail")
  List<User> searchMedical(
      @Param("userEmail") String userEmail,
      @Param("query") String query,
      @Param("location") String location,
      @Param("speciality") String speciality);

  Page<User> findByRoleName(RoleEnum name, Pageable pageable);

  Page<User> findByRoleNameAndEnabledTrue(RoleEnum name, Pageable pageable);

  @Query("SELECT u FROM User u WHERE " +
      "u.role.name = 'DOCTOR' " +
      "AND u.enabled = true " +
      "AND u.email <> :userEmail " +
      "AND (" +
      "   LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.address) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.area) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR LOWER(u.state) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
      "   OR (u.speciality IS NOT NULL AND LOWER(u.speciality.name) LIKE LOWER(CONCAT('%', :speciality, '%')))"
      +
      ")")
  List<User> searchMedicalDoctors(
      @Param("userEmail") String userEmail,
      @Param("speciality") String speciality,
      @Param("searchTerm") String searchTerm);

  Page<User> findByRole_NameNot(RoleEnum role, Pageable pageable);

  @Query("""
          SELECT u FROM User u
          LEFT JOIN u.role r
          LEFT JOIN u.speciality s
          WHERE r.name = 'DOCTOR'
            AND u.enabled = true
          AND (LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(u.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(u.city) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(u.country) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
      """)
  Page<User> searchDoctors(@Param("keyword") String keyword, Pageable pageable);

  Page<User> findBySpecialityNameAndEnabledTrue(SpecialityEnum name, Pageable pageable);

  // Find users updated after a specific timestamp
  List<User> findByUpdatedAtAfter(LocalDateTime lastSyncTime);

  // Find latest updated timestamp
  @Query("SELECT MAX(u.updatedAt) FROM User u")
  Optional<LocalDateTime> findLatestUpdateTime();
  
}
