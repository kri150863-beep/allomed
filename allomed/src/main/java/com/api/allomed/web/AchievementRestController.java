package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.api.allomed.entities.Achievement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.AchievementDTO;
import com.api.allomed.exceptions.ArchivementNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.AchievementService;

@RestController
@RequestMapping("/achievement")
public class AchievementRestController {
    
    private final AchievementService achievementService;

    public AchievementRestController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @GetMapping("/all/{userId}")
    public List<AchievementDTO> getAchievementByUser(@PathVariable Long userId) throws UserNotFoundException {
        return achievementService.getAchievementsUser(userId);
    }

    @PostMapping
    public AchievementDTO creaAchievement(@RequestBody Achievement entity) {
        return achievementService.create(entity);
    }

    @PutMapping()
    public AchievementDTO updateAchievement(@RequestBody Achievement achievement) {
        return achievementService.udpate(achievement);
    }

    @GetMapping
    public AchievementDTO getAchievement(@PathVariable Long id) throws ArchivementNotFoundException {
        return achievementService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAchievement(@PathVariable Long id) {
        String res =  achievementService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
}
