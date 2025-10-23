package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.ExperienceDTO;
import com.api.allomed.entities.Experience;

@Component
public class ExperienceMapper {
    
    // Convert Experience to ExperienceDTO
    public ExperienceDTO fromExperienceToExperienceDTO(Experience experience) {

        ExperienceDTO experienceDTO = new ExperienceDTO();
        BeanUtils.copyProperties(experience, experienceDTO);
        return experienceDTO;
    }

    // Convert ExperienceDTO to Experience
    public Experience fromExperienceDTOToExperience(ExperienceDTO experienceDTO) {
        
        Experience experience = new Experience();
        BeanUtils.copyProperties(experienceDTO, experience);
        return experience;
    }
}
