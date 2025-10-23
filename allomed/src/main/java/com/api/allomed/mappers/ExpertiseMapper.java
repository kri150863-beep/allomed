package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.ExpertiseDTO;
import com.api.allomed.entities.Expertise;

@Component
public class ExpertiseMapper {
    
    // convert Expertise to ExpertiseDTO
    public ExpertiseDTO fromExpertiseToExpertiseDTO(Expertise expertise) {

        ExpertiseDTO expertiseDTO = new ExpertiseDTO();
        BeanUtils.copyProperties(expertise, expertiseDTO);
        return expertiseDTO;
    }

    // convert ExpertiseDTO to Expertise
    public Expertise fromExpertiseDTOToExpertise(ExpertiseDTO expertiseDTO) {
        
        Expertise expertise = new Expertise();
        BeanUtils.copyProperties(expertiseDTO, expertise);
        return expertise;
    }
}
