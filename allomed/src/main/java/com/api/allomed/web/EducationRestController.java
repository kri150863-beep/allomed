package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.EducationDTO;
import com.api.allomed.entities.Education;
import com.api.allomed.exceptions.EducationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.EducationService;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/educational")
@CrossOrigin
public class EducationRestController {

    private final EducationService educationService;

    public EducationRestController(EducationService educationService) {
        this.educationService = educationService;
    }

    @GetMapping("/all/{userId}")
    public List<EducationDTO> getEducationByUser(@PathVariable Long userId) throws UserNotFoundException {
        return educationService.getEducationsUser(userId);
    }

    @PostMapping
    public EducationDTO creaEducation(@RequestBody Education entity) {
        return educationService.create(entity);
    }

    @PutMapping
    public EducationDTO updateEducation(@RequestBody Education education) {
        return educationService.udpate(education);
    }

    @GetMapping("/{id}")
    public EducationDTO getEducation(@PathVariable Long id) throws EducationNotFoundException {
        return educationService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEducation(@PathVariable Long id) {
        String res = educationService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
}
