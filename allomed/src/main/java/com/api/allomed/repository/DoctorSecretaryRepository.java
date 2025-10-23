package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.allomed.entities.DoctorSecretary;
import com.api.allomed.entities.User;

public interface DoctorSecretaryRepository extends JpaRepository<DoctorSecretary, Long> {

        List<DoctorSecretary> findByDoctorId(Long doctorId);

        Page<DoctorSecretary> findByDoctorId(Long doctorId, Pageable pageable);

        List<DoctorSecretary> findBySecretaryId(Long doctorId);

        Page<DoctorSecretary> findBySecretaryId(Long doctorId, Pageable pageable);

        @Query("SELECT ds.secretary FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorId AND ds.doctor.enabled = TRUE")
        List<User> findSecretariesByDoctorIdAndStatus(@Param("doctorId") Long doctorId);

        @Query("SELECT ds.secretary FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorID AND ds.status = 'ACCEPTED'")
        List<User> findAcceptedSecretariesByDoctor(@Param("doctorID") Long doctorID);

        /**
         * Find all secretaries (User entities) for a given doctor
         * 
         * @param doctorId The doctor's user ID
         * @return List of secretary User entities
         */
        @Query("SELECT ds.secretary FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorId")
        List<User> findSecretariesByDoctorId(@Param("doctorId") Long doctorId);


        /**
         * Find all doctors (User entities) for a given secretary
         * 
         * @param secretaryId The secretary's user ID
         * @return List of doctor User entities
         */
        @Query("SELECT ds.doctor FROM DoctorSecretary ds WHERE ds.secretary.id = :secretaryId")
        List<User> findDoctorsBySecretaryId(@Param("secretaryId") Long secretaryId);

        /**
         * Find all doctors (User entities) for a given secretary with active status
         * 
         * @param secretaryId The secretary's user ID
         * @param status      The status to filter by (e.g., "ACTIVE")
         * @return List of doctor User entities
         */
        @Query("SELECT ds.doctor FROM DoctorSecretary ds WHERE ds.secretary.id = :secretaryId AND ds.status = :status")
        List<User> findDoctorsBySecretaryIdAndStatus(@Param("secretaryId") Long secretaryId,
                        @Param("status") String status);

        /**
         * Check if a doctor-secretary relationship exists
         * 
         * @param doctorId    The doctor's user ID
         * @param secretaryId The secretary's user ID
         * @return true if relationship exists, false otherwise
         */
        @Query("SELECT COUNT(ds) > 0 FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorId AND ds.secretary.id = :secretaryId")
        boolean existsByDoctorIdAndSecretaryId(@Param("doctorId") Long doctorId,
                        @Param("secretaryId") Long secretaryId);

        /**
         * Find a specific doctor-secretary relationship
         * 
         * @param doctorId    The doctor's user ID
         * @param secretaryId The secretary's user ID
         * @return DoctorSecretary entity if exists, null otherwise
         */
        @Query("SELECT ds FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorId AND ds.secretary.id = :secretaryId")
        DoctorSecretary findByDoctorIdAndSecretaryId(@Param("doctorId") Long doctorId,
                        @Param("secretaryId") Long secretaryId);

        /**
         * Count the number of secretaries for a given doctor
         * 
         * @param doctorId The doctor's user ID
         * @return Number of secretaries
         */
        @Query("SELECT COUNT(ds) FROM DoctorSecretary ds WHERE ds.doctor.id = :doctorId")
        long countSecretariesByDoctorId(@Param("doctorId") Long doctorId);

        /**
         * Count the number of doctors for a given secretary
         * 
         * @param secretaryId The secretary's user ID
         * @return Number of doctors
         */
        @Query("SELECT COUNT(ds) FROM DoctorSecretary ds WHERE ds.secretary.id = :secretaryId")
        long countDoctorsBySecretaryId(@Param("secretaryId") Long secretaryId);
}
