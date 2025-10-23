package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.EducationDTO;
import com.api.allomed.entities.Education;
import com.api.allomed.exceptions.EducationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface EducationService {

    List<EducationDTO> getEducationsUser(Long userId) throws UserNotFoundException;

    EducationDTO getById(Long id) throws EducationNotFoundException;

    EducationDTO create(Education education) throws UserNotFoundException;

    EducationDTO udpate(Education education) throws UserNotFoundException;

    String delete(Long id);
}
