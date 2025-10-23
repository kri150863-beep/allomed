package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.ExperienceDTO;
import com.api.allomed.entities.Experience;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.ExperienceNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.ExperienceMapper;
import com.api.allomed.repository.ExperienceRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.ExperienceService;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private final ExperienceRepository experienceRepository;

    private final UserRepository userRepository;

    private final ExperienceMapper experienceMapper;

    public ExperienceServiceImpl(ExperienceRepository experienceRepository, UserRepository userRepository, ExperienceMapper experienceMapper) {
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
        this.experienceMapper = experienceMapper;
    }

    @Override
    public List<ExperienceDTO> getExperiencesUser(Long userId) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", userId);
                    return new UserNotFoundException("User not found");
                });

        showlog("Fetching experiences for user with ID '{}'.", userId);
        List<Experience> experiences = experienceRepository.findByUserOrderByIdDesc(user);

        if (experiences.isEmpty()) {
            showWarn(userId);
        }

        List<ExperienceDTO> experienceDTOs = experiences.stream()
                .map(experienceMapper::fromExperienceToExperienceDTO)
                .toList();

        showlog("Mapped {} experiences to ExperienceDTOs for user with ID '{}'.", experienceDTOs.size(), userId);
        return experienceDTOs;
    }

    @Override
    public ExperienceDTO getById(Long id) throws ExperienceNotFoundException {

        showlog("Fetching experience with ID '{}'.", id);
        Experience experience = experienceRepository.findById(id)
                .orElseThrow(() -> {
                    showError("Experience with ID '{}' not found.", id);
                    return new ExperienceNotFoundException("Experience not found");
                });
        showlog("Fetching experience with ID '{}'.", id);

        return experienceMapper.fromExperienceToExperienceDTO(experience);
    }

    @Override
    public ExperienceDTO create(Experience experience) {

        showlog("Creating experience with ID '{}'.", experience.getId());
        experience.setCreatedAt(new Date());
        experience.setUpdatedAt(new Date());
        experienceRepository.save(experience);

        showlog("Experience with ID '{}' successfully created.", experience.getId());
        ExperienceDTO experienceDTO = experienceMapper.fromExperienceToExperienceDTO(experience);
        showlog("Mapped experience with ID '{}' to ExperienceDTO.", experience.getId());

        return experienceDTO;
    }

    @Override
    public ExperienceDTO udpate(Experience experience) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", experience.getUser().getId());
        userRepository.findById(experience.getUser().getId())
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", experience.getUser().getId());
                    return new UserNotFoundException("User not found");
                });

        showlog("Saving experience with ID '{}'.", experience.getId());
        experience.setUpdatedAt(new Date());
        experienceRepository.save(experience);

        showlog("Successfully saved experience with ID '{}'.", experience.getId());
        ExperienceDTO experienceDTO = experienceMapper.fromExperienceToExperienceDTO(experience);

        showlog("Mapped experience with ID '{}' to ExperienceDTO.", experience.getId());
        return experienceDTO;
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete experience with ID '{}'.", id);
        experienceRepository.deleteById(id);

        showlog("Deleted experience with ID '{}'.", id);
        return "Experience deleted successfully";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(ExperienceServiceImpl.class, message, args);
    }

    private void showWarn(Object... args) {
        Showlog.warning(ExperienceServiceImpl.class, "No experiences found for user with ID '{}'.", args);
    }

    private void showError(String message, Object... args) {
        Showlog.error(ExperienceServiceImpl.class, message, args);
    }
}
