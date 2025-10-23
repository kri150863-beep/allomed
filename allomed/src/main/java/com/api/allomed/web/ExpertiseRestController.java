package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.ExpertiseDTO;
import com.api.allomed.entities.Expertise;
import com.api.allomed.services.interfaces.ExpertiseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/expertise")
public class ExpertiseRestController {
    
    private final ExpertiseService expertiseService;

    public ExpertiseRestController(ExpertiseService expertiseService) {
        this.expertiseService = expertiseService;
    }

    @GetMapping("/all/{userId}")
    public List<ExpertiseDTO> getExpertiseByUser(@PathVariable Long userId) {
        return expertiseService.findByUser(userId);
    }

    @PostMapping
    public ExpertiseDTO creaExpertise(@RequestBody Expertise expertise) {
        return expertiseService.create(expertise);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteExpertise(@PathVariable Long id) {
        String res = expertiseService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
    
}
