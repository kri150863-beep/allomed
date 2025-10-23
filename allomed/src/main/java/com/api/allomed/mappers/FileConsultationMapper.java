package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.FileConsultationDTO;
import com.api.allomed.entities.FileConsultation;

@Component
public class FileConsultationMapper {

    // Convert FileConsultation to FileConsultationDTO
    public FileConsultationDTO fromFileConsultationToFileConsultationDTO(FileConsultation fileConsultation) {

        FileConsultationDTO fileConsultationDTO = new FileConsultationDTO();
        BeanUtils.copyProperties(fileConsultation, fileConsultationDTO);
        return fileConsultationDTO;
    }

    // Convert FileConsultationDTO to FileConsultation
    public FileConsultation fromFileConsultationDTOToFileConsultation(FileConsultationDTO fileConsultationDTO) {
        
        FileConsultation fileConsultation = new FileConsultation();
        BeanUtils.copyProperties(fileConsultationDTO, fileConsultation);
        return fileConsultation;
    }
}
