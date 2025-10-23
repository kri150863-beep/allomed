package com.api.allomed.services.interfaces;

import java.util.List;

import org.springframework.data.domain.Page;

import com.api.allomed.dtos.DoctorSecretaryDTO;
import com.api.allomed.dtos.SecretaryDTO;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.DoctorSecretary;
import com.api.allomed.entities.User;

/**
 * Service interface for managing doctor-secretary relationships
 */
public interface DoctorSecretaryService {

    DoctorSecretary assignSecretaryToDoctor(Long doctorId, Long secretaryId);

    List<UserRequestDTO> getActiveSecretariesForDoctor(Long doctorId);

    Page<DoctorSecretaryDTO> getActiveLinkedSecretariesForDoctor(Long doctorId, int page, int size);

    Page<DoctorSecretaryDTO> getActiveLinkedDoctorsForSecretary(Long secretaryId, int page, int size);

    List<DoctorSecretaryDTO> getActiveLinkedDoctorsForSecretary(Long secretaryId);

    DoctorSecretary updateRelationshipStatus(Long doctorSecretaryID, String newStatus);
    
    List<SecretaryDTO> getActiveLinkedSecretary(Long doctorID);

    /**
     * Get all secretaries for a given doctor
     * 
     * @param doctorId The doctor's user ID
     * @return List of secretary User entities
     */
    List<User> getSecretariesForDoctor(Long doctorId);

    /**
     * Get all doctors for a given secretary
     * 
     * @param secretaryId The secretary's user ID
     * @return List of doctor User entities
     */
    List<User> getDoctorsForSecretary(Long secretaryId);

    /**
     * Remove a doctor-secretary relationship
     * 
     * @param doctorId    The doctor's user ID
     * @param secretaryId The secretary's user ID
     * @return true if relationship was removed, false if it didn't exist
     */
    boolean removeSecretaryFromDoctor(Long doctorId, Long secretaryId);

    /**
     * Check if a doctor-secretary relationship exists
     * 
     * @param doctorId    The doctor's user ID
     * @param secretaryId The secretary's user ID
     * @return true if relationship exists, false otherwise
     */
    boolean relationshipExists(Long doctorId, Long secretaryId);

    /**
     * Get a specific doctor-secretary relationship
     * 
     * @param doctorId    The doctor's user ID
     * @param secretaryId The secretary's user ID
     * @return DoctorSecretary entity if exists, null otherwise
     */
    DoctorSecretary getRelationship(Long doctorId, Long secretaryId);

    /**
     * Count the number of secretaries for a given doctor
     * 
     * @param doctorId The doctor's user ID
     * @return Number of secretaries
     */
    long countSecretariesForDoctor(Long doctorId);

    /**
     * Count the number of doctors for a given secretary
     * 
     * @param secretaryId The secretary's user ID
     * @return Number of doctors
     */
    long countDoctorsForSecretary(Long secretaryId);

    /**
     * Get all doctor-secretary relationships
     * 
     * @return List of all DoctorSecretary entities
     */
    List<DoctorSecretary> getAllRelationships();

    /**
     * Get all doctor-secretary relationships for a specific doctor
     * 
     * @param doctorId The doctor's user ID
     * @return List of DoctorSecretary entities
     */
    List<DoctorSecretary> getRelationshipsForDoctor(Long doctorId);

    /**
     * Get all doctor-secretary relationships for a specific secretary
     * 
     * @param secretaryId The secretary's user ID
     * @return List of DoctorSecretary entities
     */
    List<DoctorSecretary> getRelationshipsForSecretary(Long secretaryId);

}
