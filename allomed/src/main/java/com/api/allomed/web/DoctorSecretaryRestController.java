package com.api.allomed.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.DoctorSecretaryDTO;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.DoctorSecretary;
import com.api.allomed.entities.User;
import com.api.allomed.services.interfaces.DoctorSecretaryService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/doctor-secretary")
@Tag(name = "Doctor-Secretary Management", description = "APIs for managing doctor-secretary relationships")
public class DoctorSecretaryRestController {

    private final DoctorSecretaryService doctorSecretaryService;

    public DoctorSecretaryRestController(DoctorSecretaryService doctorSecretaryService) {
        this.doctorSecretaryService = doctorSecretaryService;
    }

    @PostMapping("/assign/{doctorID}/{secretaryID}")
    public ResponseEntity<DoctorSecretary> assignSecretaryToDoctor(
            @PathVariable Long doctorID,
            @PathVariable Long secretaryID) {
        try {
            DoctorSecretary relationship = doctorSecretaryService.assignSecretaryToDoctor(doctorID, secretaryID);
            return ResponseEntity.status(HttpStatus.CREATED).body(relationship);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/doctor/{doctorId}/secretaries/active")
    public ResponseEntity<List<UserRequestDTO>> getActiveSecretariesForDoctor(
            @PathVariable Long doctorId) {
        try {
            List<UserRequestDTO> secretaries = doctorSecretaryService.getActiveSecretariesForDoctor(doctorId);
            return ResponseEntity.ok(secretaries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/doctor/{doctorId}/linked-secretaries/active")
    public ResponseEntity<Page<DoctorSecretaryDTO>> getActiveLinkedSecretariesForDoctor(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<DoctorSecretaryDTO> secretaries = doctorSecretaryService.getActiveLinkedSecretariesForDoctor(doctorId, page, size);
            return ResponseEntity.ok(secretaries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/secretary/{secretaryId}/linked-doctors/activePag")
    public ResponseEntity<Page<DoctorSecretaryDTO>> getActiveLinkedDoctorsForSecretary(
            @PathVariable Long secretaryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<DoctorSecretaryDTO> doctors = doctorSecretaryService.getActiveLinkedDoctorsForSecretary(secretaryId, page, size);
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }    
    
    @GetMapping("/secretary/{secretaryId}/linked-doctors/active")
    public ResponseEntity<List<DoctorSecretaryDTO>> getActiveLinkedDoctorsForSecretaryactive(
            @PathVariable Long secretaryId) {
        try {
            List<DoctorSecretaryDTO> doctors = doctorSecretaryService.getActiveLinkedDoctorsForSecretary(secretaryId);
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/update-status/{doctorSecretaryID}")
    public ResponseEntity<Map<String, String>> updateRelationshipStatus(
            @PathVariable Long doctorSecretaryID,
            @RequestParam String status) {

        Map<String, String> response = new HashMap<>();

        try {
            DoctorSecretary relationship = doctorSecretaryService.updateRelationshipStatus(doctorSecretaryID, status);

            response.put("message", "Relationship " + status);
            if (relationship != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("message", "Failed to update status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @GetMapping("/doctor/{doctorId}/secretaries")
    public ResponseEntity<List<User>> getSecretariesForDoctor(
            @PathVariable Long doctorId) {
        try {
            List<User> secretaries = doctorSecretaryService.getSecretariesForDoctor(doctorId);
            return ResponseEntity.ok(secretaries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/secretary/{secretaryId}/doctors")
    public ResponseEntity<List<User>> getDoctorsForSecretary(
            @PathVariable Long secretaryId) {
        try {
            List<User> doctors = doctorSecretaryService.getDoctorsForSecretary(secretaryId);
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<Void> removeSecretaryFromDoctor(
            @RequestParam Long doctorId,
            @RequestParam Long secretaryId) {
        try {
            boolean removed = doctorSecretaryService.removeSecretaryFromDoctor(doctorId, secretaryId);
            if (removed) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> relationshipExists(
            @RequestParam Long doctorId,
            @RequestParam Long secretaryId) {
        try {
            boolean exists = doctorSecretaryService.relationshipExists(doctorId, secretaryId);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/relationship")
    public ResponseEntity<DoctorSecretary> getRelationship(
            @RequestParam Long doctorId,
            @RequestParam Long secretaryId) {
        try {
            DoctorSecretary relationship = doctorSecretaryService.getRelationship(doctorId, secretaryId);
            if (relationship != null) {
                return ResponseEntity.ok(relationship);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/doctor/{doctorId}/count")
    public ResponseEntity<Long> countSecretariesForDoctor(
            @PathVariable Long doctorId) {
        try {
            long count = doctorSecretaryService.countSecretariesForDoctor(doctorId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/secretary/{secretaryId}/count")
    public ResponseEntity<Long> countDoctorsForSecretary(
            @PathVariable Long secretaryId) {
        try {
            long count = doctorSecretaryService.countDoctorsForSecretary(secretaryId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<DoctorSecretary>> getAllRelationships() {
        try {
            List<DoctorSecretary> relationships = doctorSecretaryService.getAllRelationships();
            return ResponseEntity.ok(relationships);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
