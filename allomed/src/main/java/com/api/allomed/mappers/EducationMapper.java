package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.EducationDTO;
import com.api.allomed.entities.Education;

@Component
public class EducationMapper {
    
    // Convert Education to EducationDTO
    public EducationDTO fromEducationToEducationDTO(Education education) {

        EducationDTO educationDTO = new EducationDTO();
        BeanUtils.copyProperties(education, educationDTO);
        return educationDTO;
    }

    // Convert EducationDTO to Education
    public Education fromEducationDTOToEducation(EducationDTO educationDTO) {
        
        Education education = new Education();
        BeanUtils.copyProperties(educationDTO, education);
        return education;
    }
}
