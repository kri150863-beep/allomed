package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.ExperienceDTO;
import com.api.allomed.entities.Experience;
import com.api.allomed.exceptions.ExperienceNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface ExperienceService {
    
    List<ExperienceDTO> getExperiencesUser(Long userId) throws UserNotFoundException;

    ExperienceDTO getById(Long id) throws ExperienceNotFoundException;

    ExperienceDTO create(Experience experience);

    ExperienceDTO udpate(Experience experience);

    String delete(Long id);
}
