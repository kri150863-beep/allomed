package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.ExpertiseDTO;
import com.api.allomed.entities.Expertise;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.ExpertiseMapper;
import com.api.allomed.repository.ExpertiseRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.ExpertiseService;

@Service
public class ExpertiseServiceImpl implements ExpertiseService {

    private final ExpertiseRepository expertiseRepository;

    private final UserRepository userRepository;

    private final ExpertiseMapper expertiseMapper;

    public ExpertiseServiceImpl(ExpertiseRepository expertiseRepository, UserRepository userRepository, ExpertiseMapper expertiseMapper) {
        this.expertiseRepository = expertiseRepository;
        this.userRepository = userRepository;
        this.expertiseMapper = expertiseMapper;
    }

    @Override
    public List<ExpertiseDTO> findByUser(Long userId) {

        showlog("Fetching user with ID '{}'.", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    showError(userId);
                    return new UserNotFoundException("User not found");
                });

        showlog("Fetching expertise records for user with ID '{}'.", userId);
        List<Expertise> experiences = expertiseRepository.findByUser(user);

        if (experiences.isEmpty()) {
            showWarn(userId);
        }

        List<ExpertiseDTO> expertiseDTOs = experiences.stream()
                .map(expertiseMapper::fromExpertiseToExpertiseDTO)
                .toList();

        showlog("Mapped {} expertise records to ExpertiseDTOs for user with ID '{}'.", expertiseDTOs.size(), userId);
        return expertiseDTOs;
    }

    @Override
    public ExpertiseDTO create(Expertise expertise) {

        showlog("Saving expertise with ID '{}'.", expertise.getId());
        expertise.setCreatedAt(new Date());
        expertise.setUpdatedAt(new Date());
        expertiseRepository.save(expertise);

        showlog("Successfully saved expertise with ID '{}'.", expertise.getId());
        ExpertiseDTO expertiseDTO = expertiseMapper.fromExpertiseToExpertiseDTO(expertise);

        showlog("Mapped expertise with ID '{}' to ExpertiseDTO.", expertise.getId());
        return expertiseDTO;
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete expertise with ID '{}'.", id);
        expertiseRepository.deleteById(id);

        showlog("Successfully deleted expertise with ID '{}'.", id);

        return "Expertise deleted";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(ExpertiseServiceImpl.class, message, args);
    }

    private void showWarn(Object... args) {
        Showlog.warning(ExpertiseServiceImpl.class, "No expertise records found for user with ID '{}'.", args);
    }

    private void showError(Object... args) {
        Showlog.error(ExpertiseServiceImpl.class, "User with ID '{}' not found.", args);
    }
}
