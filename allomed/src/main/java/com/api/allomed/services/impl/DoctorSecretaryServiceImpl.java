package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.Showlog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.allomed.dtos.DoctorSecretaryDTO;
import com.api.allomed.dtos.SecretaryDTO;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.DoctorSecretary;
import com.api.allomed.entities.User;
import com.api.allomed.enums.StatutDoctorSecretaryEnum;
import com.api.allomed.mappers.DoctorSecretaryMapper;
import com.api.allomed.mappers.UserRequestMapper;
import com.api.allomed.repository.DoctorSecretaryRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.DoctorSecretaryService;

@Service
@Transactional
public class DoctorSecretaryServiceImpl implements DoctorSecretaryService {

    private final DoctorSecretaryRepository doctorSecretaryRepository;
    private final UserRepository userRepository;
    private final UserRequestMapper userRequestMapper;
    private final DoctorSecretaryMapper doctorSecretaryMapper;

    public DoctorSecretaryServiceImpl(DoctorSecretaryRepository doctorSecretaryRepository,
            UserRepository userRepository, UserRequestMapper userRequestMapper,
            DoctorSecretaryMapper doctorSecretaryMapper) {
        this.doctorSecretaryRepository = doctorSecretaryRepository;
        this.userRepository = userRepository;
        this.userRequestMapper = userRequestMapper;
        this.doctorSecretaryMapper = doctorSecretaryMapper;
    }

    @Override
    public DoctorSecretary assignSecretaryToDoctor(Long doctorId, Long secretaryId) {
        // Check if relationship already exists
        if (relationshipExists(doctorId, secretaryId)) {
            throw new IllegalArgumentException("Doctor-Secretary relationship already exists");
        }

        // Get doctor and secretary entities
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));
        User secretary = userRepository.findById(secretaryId)
                .orElseThrow(() -> new IllegalArgumentException("Secretary not found with ID: " + secretaryId));

        // Validate roles
        if (!"DOCTOR".equals(doctor.getRole().getName().toString())) {
            throw new IllegalArgumentException("User with ID " + doctorId + " is not a doctor");
        }
        if (!"SECRETARY".equals(secretary.getRole().getName().toString())) {
            throw new IllegalArgumentException("User with ID " + secretaryId + " is not a secretary");
        }

        // Create new relationship
        DoctorSecretary relationship = new DoctorSecretary();
        relationship.setDoctor(doctor);
        relationship.setSecretary(secretary);
        relationship
                .setStatus(StatutDoctorSecretaryEnum.PENDING);
        relationship.setCreatedAt(new Date());
        relationship.setUpdatedAt(new Date());

        return doctorSecretaryRepository.save(relationship);
    }

    @Override
    public List<UserRequestDTO> getActiveSecretariesForDoctor(Long doctorId) {
        List<User> secretaries = doctorSecretaryRepository.findSecretariesByDoctorIdAndStatus(doctorId);
        return secretaries.stream()
                .map(userRequestMapper::fromUserRequestToUserRequestDTO)
                .toList();
    }

    @Override
    public List<SecretaryDTO> getActiveLinkedSecretary(Long doctorId) {
        List<User> secretaries = doctorSecretaryRepository.findAcceptedSecretariesByDoctor(doctorId);
        return secretaries.stream()
                .map(userRequestMapper::fromUserToSecretaryDTO)
                .toList();
    }

    @Override
    public Page<DoctorSecretaryDTO> getActiveLinkedSecretariesForDoctor(Long doctorId, int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<DoctorSecretary> relationships = doctorSecretaryRepository.findByDoctorId(doctorId, pageable);
        return relationships.map(doctorSecretaryMapper::fromDoctorSecretaryToSecretaryDTO);
    }

    @Override
    public Page<DoctorSecretaryDTO> getActiveLinkedDoctorsForSecretary(Long secretaryId, int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<DoctorSecretary> relationships = doctorSecretaryRepository.findBySecretaryId(secretaryId, pageable);

        if (relationships.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", relationships.getTotalElements());
        }

        return relationships
                .map(doctorSecretaryMapper::fromDoctorSecretaryToDoctorDTO);
    }

    @Override
    public List<DoctorSecretaryDTO> getActiveLinkedDoctorsForSecretary(Long secretaryId) {

        List<DoctorSecretary> relationships = doctorSecretaryRepository.findBySecretaryId(secretaryId);
        if (relationships.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", relationships.size());
        }

        return relationships.stream()
                .map(doctorSecretaryMapper::fromDoctorSecretaryToDoctorDTO)
                .toList();
    }

    @Override
    public DoctorSecretary updateRelationshipStatus(Long doctorSecretaryID, String newStatus) {

        @SuppressWarnings("OptionalGetWithoutIsPresent")
        DoctorSecretary relationship = doctorSecretaryRepository.findById(doctorSecretaryID).get();
        relationship.setStatus(StatutDoctorSecretaryEnum.valueOf(newStatus));
        relationship.setUpdatedAt(new Date());
        return doctorSecretaryRepository.save(relationship);
    }

    @Override
    public List<User> getSecretariesForDoctor(Long doctorId) {
        return doctorSecretaryRepository.findSecretariesByDoctorId(doctorId);
    }

    @Override
    public List<User> getDoctorsForSecretary(Long secretaryId) {
        return doctorSecretaryRepository.findDoctorsBySecretaryId(secretaryId);
    }

    @Override
    public boolean removeSecretaryFromDoctor(Long doctorId, Long secretaryId) {
        DoctorSecretary relationship = doctorSecretaryRepository.findByDoctorIdAndSecretaryId(doctorId, secretaryId);
        if (relationship != null) {
            doctorSecretaryRepository.delete(relationship);
            return true;
        }
        return false;
    }

    @Override
    public boolean relationshipExists(Long doctorId, Long secretaryId) {
        return doctorSecretaryRepository.existsByDoctorIdAndSecretaryId(doctorId, secretaryId);
    }

    @Override
    public DoctorSecretary getRelationship(Long doctorId, Long secretaryId) {
        return doctorSecretaryRepository.findByDoctorIdAndSecretaryId(doctorId, secretaryId);
    }

    @Override
    public long countSecretariesForDoctor(Long doctorId) {
        return doctorSecretaryRepository.countSecretariesByDoctorId(doctorId);
    }

    @Override
    public long countDoctorsForSecretary(Long secretaryId) {
        return doctorSecretaryRepository.countDoctorsBySecretaryId(secretaryId);
    }

    @Override
    public List<DoctorSecretary> getAllRelationships() {
        return doctorSecretaryRepository.findAll();
    }

    @Override
    public List<DoctorSecretary> getRelationshipsForDoctor(Long doctorId) {
        return doctorSecretaryRepository.findByDoctorId(doctorId);
    }

    @Override
    public List<DoctorSecretary> getRelationshipsForSecretary(Long secretaryId) {
        // We need to add this method to the repository
        return doctorSecretaryRepository.findAll().stream()
                .filter(ds -> ds.getSecretary().getId().equals(secretaryId))
                .toList();
    }

    private void showlog(String message, Object... args) {
        Showlog.show(ConsultationServiceImpl.class, message, args);
    }

    private void showWarn(String message, Object... args) {
        Showlog.warning(ConsultationServiceImpl.class, message, args);
    }
}
