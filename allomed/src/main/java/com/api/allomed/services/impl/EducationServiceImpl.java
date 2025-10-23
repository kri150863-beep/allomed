package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.EducationDTO;
import com.api.allomed.entities.Education;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.EducationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.EducationMapper;
import com.api.allomed.repository.EducationRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.EducationService;

@Service
public class EducationServiceImpl implements EducationService {

    private final EducationRepository educationRepository;

    private final UserRepository userRepository;

    private final EducationMapper educationMapper;

    public EducationServiceImpl(EducationRepository educationRepository, UserRepository userRepository, EducationMapper educationMapper) {
        this.educationRepository = educationRepository;
        this.userRepository = userRepository;
        this.educationMapper = educationMapper;
    }

    @Override
    public List<EducationDTO> getEducationsUser(Long userId) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", userId);
                    return new UserNotFoundException("User not found");
                });

        showlog("Fetching educations for user with ID '{}'.", userId);
        List<Education> educations = educationRepository.findByUserOrderByIdDesc(user);

        if (educations.isEmpty()) {
            showWarn(userId);
        }

        List<EducationDTO> educationDTOs = educations.stream()
                .map(educationMapper::fromEducationToEducationDTO)
                .toList();
        showlog("Mapped {} educations to EducationDTOs for user with ID '{}'.", educationDTOs.size(), userId);

        return educationDTOs;
    }

    @Override
    public EducationDTO getById(Long id) throws EducationNotFoundException {

        showlog("Fetching education with ID '{}'.", id);
        Education education = educationRepository.findById(id)
                .orElseThrow(() -> {
                    showError("Education with ID '{}' not found.", id);
                    return new EducationNotFoundException("Education not found");
                });

        showlog("Successfully fetched  education with ID '{}'.", id);
        return educationMapper.fromEducationToEducationDTO(education);
    }

    @Override
    public EducationDTO create(Education education) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", education.getUser().getId());
        userRepository.findById(education.getUser().getId())
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", education.getUser().getId());
                    return new UserNotFoundException("User not found");
                });

        showlog("Saving education with ID '{}'.", education.getId());
        education.setCreatedAt(new Date());
        education.setUpdatedAt(new Date());
        educationRepository.save(education);
        showlog("Mapped education with ID '{}' to EducationDTO.", education.getId());

        return educationMapper.fromEducationToEducationDTO(education);
    }

    @Override
    public EducationDTO udpate(Education education) throws UserNotFoundException {

        showlog("Saving education with ID '{}'.", education.getId());
        education.setUpdatedAt(new Date());
        educationRepository.save(education);
        showlog("Mapped education with ID '{}' to EducationDTO.", education.getId());

        return educationMapper.fromEducationToEducationDTO(education);
    }

    @Override
    public String delete(Long id) {
        
        showlog("Attempting to delete education with ID '{}'.", id);
        educationRepository.deleteById(id);

        showlog("Education with ID '{}' deleted successfully.", id);
        return "Education deleted successfully";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(EducationServiceImpl.class, message, args);
    }

    private void showError(String message, Object... args) {
        Showlog.error(EducationServiceImpl.class, message, args);
    }

    private void showWarn(Object... args) {
        Showlog.warning(EducationServiceImpl.class, "No educations found for user with ID '{}'.", args);
    }
}
