package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.search.MedicalDTO;
import com.api.allomed.entities.User;

@Component
public class MedicalMapper {
    
    // convert user to medicalDTO
    public MedicalDTO fromUserToMedicalDTO(User user) {

        MedicalDTO medicalDTO = new MedicalDTO();
        BeanUtils.copyProperties(user, medicalDTO);
        return medicalDTO;
    }
}
