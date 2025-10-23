package com.api.allomed.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.DoctorSecretary;
import com.api.allomed.entities.Role;
import com.api.allomed.entities.User;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.repository.DoctorSecretaryRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.impl.DoctorSecretaryServiceImpl;

@ExtendWith(MockitoExtension.class)
class DoctorSecretaryServiceTest {

    @Mock
    private DoctorSecretaryRepository doctorSecretaryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DoctorSecretaryServiceImpl doctorSecretaryService;

    private User doctor;
    private User secretary1;
    private User secretary2;
    private Role doctorRole;
    private Role secretaryRole;

    @BeforeEach
    void setUp() {
        // Create roles
        doctorRole = new Role();
        doctorRole.setId(1L);
        doctorRole.setName(RoleEnum.DOCTOR);

        secretaryRole = new Role();
        secretaryRole.setId(2L);
        secretaryRole.setName(RoleEnum.SECRETARY);

        // Create doctor
        doctor = new User();
        doctor.setId(1L);
        doctor.setFirstName("Dr. John");
        doctor.setLastName("Doe");
        doctor.setEmail("john.doe@example.com");
        doctor.setRole(doctorRole);

        // Create secretaries
        secretary1 = new User();
        secretary1.setId(2L);
        secretary1.setFirstName("Jane");
        secretary1.setLastName("Smith");
        secretary1.setEmail("jane.smith@example.com");
        secretary1.setRole(secretaryRole);

        secretary2 = new User();
        secretary2.setId(3L);
        secretary2.setFirstName("Alice");
        secretary2.setLastName("Johnson");
        secretary2.setEmail("alice.johnson@example.com");
        secretary2.setRole(secretaryRole);
    }

    @Test
    void testGetSecretariesForDoctor() {
        // Arrange
        Long doctorId = 1L;
        List<User> expectedSecretaries = Arrays.asList(secretary1, secretary2);
        
        when(doctorSecretaryRepository.findSecretariesByDoctorId(doctorId))
            .thenReturn(expectedSecretaries);

        // Act
        List<User> actualSecretaries = doctorSecretaryService.getSecretariesForDoctor(doctorId);

        // Assert
        assertEquals(expectedSecretaries.size(), actualSecretaries.size());
        assertEquals(expectedSecretaries, actualSecretaries);
        verify(doctorSecretaryRepository).findSecretariesByDoctorId(doctorId);
    }

    @Test
    void testGetActiveSecretariesForDoctor() {
        // Arrange
        Long doctorId = 1L;
        List<User> expectedSecretaries = Collections.singletonList(secretary1);
        
        when(doctorSecretaryRepository.findSecretariesByDoctorIdAndStatus(doctorId))
            .thenReturn(expectedSecretaries);

        // Act
        List<UserRequestDTO> actualSecretaries = doctorSecretaryService.getActiveSecretariesForDoctor(doctorId);

        // Assert
        assertEquals(expectedSecretaries.size(), actualSecretaries.size());
        assertEquals(expectedSecretaries, actualSecretaries);
        verify(doctorSecretaryRepository).findSecretariesByDoctorIdAndStatus(doctorId);
    }

    @Test
    void testAssignSecretaryToDoctor_Success() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;
        String status = "ACTIVE";

        when(doctorSecretaryRepository.existsByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(false);
        when(userRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(secretaryId)).thenReturn(Optional.of(secretary1));
        when(doctorSecretaryRepository.save(any(DoctorSecretary.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DoctorSecretary result = doctorSecretaryService.assignSecretaryToDoctor(doctorId, secretaryId);

        // Assert
        assertNotNull(result);
        assertEquals(doctor, result.getDoctor());
        assertEquals(secretary1, result.getSecretary());
        assertEquals(status, result.getStatus());
        verify(doctorSecretaryRepository).save(any(DoctorSecretary.class));
    }

    @Test
    void testAssignSecretaryToDoctor_RelationshipAlreadyExists() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;
        when(doctorSecretaryRepository.existsByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> doctorSecretaryService.assignSecretaryToDoctor(doctorId, secretaryId));

        verify(doctorSecretaryRepository, never()).save(any(DoctorSecretary.class));
    }

    @Test
    void testAssignSecretaryToDoctor_DoctorNotFound() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;
        when(doctorSecretaryRepository.existsByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(false);
        when(userRepository.findById(doctorId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> doctorSecretaryService.assignSecretaryToDoctor(doctorId, secretaryId));

        verify(doctorSecretaryRepository, never()).save(any(DoctorSecretary.class));
    }

    @Test
    void testRemoveSecretaryFromDoctor_Success() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;
        DoctorSecretary relationship = new DoctorSecretary();
        relationship.setDoctor(doctor);
        relationship.setSecretary(secretary1);

        when(doctorSecretaryRepository.findByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(relationship);

        // Act
        boolean result = doctorSecretaryService.removeSecretaryFromDoctor(doctorId, secretaryId);

        // Assert
        assertTrue(result);
        verify(doctorSecretaryRepository).delete(relationship);
    }

    @Test
    void testRemoveSecretaryFromDoctor_RelationshipNotFound() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;

        when(doctorSecretaryRepository.findByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(null);

        // Act
        boolean result = doctorSecretaryService.removeSecretaryFromDoctor(doctorId, secretaryId);

        // Assert
        assertFalse(result);
        verify(doctorSecretaryRepository, never()).delete(any(DoctorSecretary.class));
    }

    @Test
    void testRelationshipExists() {
        // Arrange
        Long doctorId = 1L;
        Long secretaryId = 2L;

        when(doctorSecretaryRepository.existsByDoctorIdAndSecretaryId(doctorId, secretaryId))
            .thenReturn(true);

        // Act
        boolean result = doctorSecretaryService.relationshipExists(doctorId, secretaryId);

        // Assert
        assertTrue(result);
        verify(doctorSecretaryRepository).existsByDoctorIdAndSecretaryId(doctorId, secretaryId);
    }

    @Test
    void testCountSecretariesForDoctor() {
        // Arrange
        Long doctorId = 1L;
        long expectedCount = 2L;

        when(doctorSecretaryRepository.countSecretariesByDoctorId(doctorId))
            .thenReturn(expectedCount);

        // Act
        long actualCount = doctorSecretaryService.countSecretariesForDoctor(doctorId);

        // Assert
        assertEquals(expectedCount, actualCount);
        verify(doctorSecretaryRepository).countSecretariesByDoctorId(doctorId);
    }
}
