package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.ExperienceDTO;
import com.api.allomed.entities.Experience;
import com.api.allomed.exceptions.ExperienceNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.ExperienceService;

@RestController
@RequestMapping("/experience")
public class ExperienceRestController {
    
    private final ExperienceService experienceService;

    public ExperienceRestController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping("/all/{userId}")
    public List<ExperienceDTO> getExperienceByUser(@PathVariable Long userId) throws UserNotFoundException {
        return experienceService.getExperiencesUser(userId);
    }

    @PostMapping
    public ExperienceDTO creaExperience(@RequestBody Experience experience) {
        return experienceService.create(experience);
    }

    @PutMapping
    public ExperienceDTO updateExperience(@RequestBody Experience experience) {
        return experienceService.udpate(experience);
    }

    @GetMapping("/{id}")
    public ExperienceDTO getExperience(@PathVariable Long id) throws ExperienceNotFoundException {
        return experienceService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteExperience(@PathVariable Long id) {
        String res = experienceService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
}
