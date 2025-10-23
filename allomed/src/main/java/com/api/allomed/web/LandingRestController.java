package com.api.allomed.web;

import com.api.allomed.dtos.AchievementDTO;
import com.api.allomed.dtos.AvailabilityLocationDTO;
import com.api.allomed.dtos.EducationDTO;
import com.api.allomed.dtos.ExperienceDTO;
import com.api.allomed.dtos.ExpertiseDTO;
import com.api.allomed.dtos.InfoDTO;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.Speciality;
import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.roles.SpecialityNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.AchievementService;
import com.api.allomed.services.interfaces.EducationService;
import com.api.allomed.services.interfaces.ExperienceService;
import com.api.allomed.services.interfaces.ExpertiseService;
import com.api.allomed.services.interfaces.FileProfileService;
import com.api.allomed.services.interfaces.LandingService;
import com.api.allomed.services.interfaces.SpecialityService;
import com.api.allomed.services.interfaces.UserService;

import java.util.List;
import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/landing")
public class LandingRestController {

    private final LandingService landingService;
    private final UserService userService;
    private final FileProfileService fileProfileService;
    private final AchievementService achievementService;
    private final EducationService educationService;
    private final ExpertiseService expertiseService;
    private final ExperienceService experienceService;
    private final SpecialityService specialityService;

    public LandingRestController(LandingService landingService, UserService userService,
            FileProfileService fileProfileService,
            AchievementService achievementService, EducationService educationService,
            ExpertiseService expertiseService, ExperienceService experienceService,
            SpecialityService specialityService) {
        this.landingService = landingService;
        this.userService = userService;
        this.fileProfileService = fileProfileService;
        this.achievementService = achievementService;
        this.educationService = educationService;
        this.expertiseService = expertiseService;
        this.experienceService = experienceService;
        this.specialityService = specialityService;
    }

    @GetMapping("/doctors")
    public Page<UserRequestDTO> findAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {
        return userService.findLandingDoctors(page, size);
    }

    @GetMapping("/profile/{username}")
    public UserRequestDTO getByUsername(@PathVariable String username) throws UserNotFoundException {
        return userService.findUserByUsername(username);
    }

    @GetMapping("/get-file")
    public ResponseEntity<Resource> getFile(@RequestParam String path) {
        return fileProfileService.getFileById(path);
    }

    @GetMapping("/educationals/{id}")
    public List<EducationDTO> getEducationals(@PathVariable Long id) {
        return educationService.getEducationsUser(id);
    }

    @GetMapping("/expertises/{id}")
    public List<ExpertiseDTO> getExpertises(@PathVariable Long id) {
        return expertiseService.findByUser(id);
    }

    @GetMapping("/experiences/{id}")
    public List<ExperienceDTO> getExperiences(@PathVariable Long id) {
        return experienceService.getExperiencesUser(id);
    }

    @GetMapping("/achievements/{id}")
    public List<AchievementDTO> getAchievements(@PathVariable Long id) {
        return achievementService.getAchievementsUser(id);
    }

    @GetMapping("/availabilties-locations/{id}")
    public List<AvailabilityLocationDTO> getAvailabilityLocation(@PathVariable Long id)
            throws UserNotFoundException, DayNotFoundException {
        return landingService.getAvailabilityLocation(id);
    }

    @GetMapping("/search")
    public Page<UserRequestDTO> searchDoctors(
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {
        return userService.searchDoctors(keyword, page, size);
    }

    @GetMapping("/speciality/{name}")
    public Optional<Speciality> getByName(@PathVariable String name) throws SpecialityNotFoundException {
        return specialityService.findByName(SpecialityEnum.valueOf(name.replace("-", "_").toUpperCase()));
    }

    @GetMapping("/doctors/{specialityName}")
    public Page<UserRequestDTO> searchDoctorsBySpeciality(
            @PathVariable String specialityName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {
        return userService.findLandingDoctorBySpeciality(
                SpecialityEnum.valueOf(specialityName.replace("-", "_").toUpperCase()), page, size);
    }

    @GetMapping("/infos")
    public List<InfoDTO> getInfos() {
        return landingService.getInfos();
    }
}
