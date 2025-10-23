package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.DoctorSecretaryDTO;
import com.api.allomed.entities.DoctorSecretary;

@Component
public class DoctorSecretaryMapper {

    private final UserRequestMapper userRequestMapper;

    public DoctorSecretaryMapper(UserRequestMapper userRequestMapper) {
        this.userRequestMapper = userRequestMapper;
    }

    // Convert Experience to ExperienceDTO
    public DoctorSecretaryDTO fromDoctorSecretaryToSecretaryDTO(DoctorSecretary doctorSecretary) {

        DoctorSecretaryDTO doctorSecretaryDTO = new DoctorSecretaryDTO();

        BeanUtils.copyProperties(doctorSecretary, doctorSecretaryDTO);
        doctorSecretaryDTO
                .setSecretary(userRequestMapper.fromUserRequestToUserRequestDTO(doctorSecretary.getSecretary()));

        return doctorSecretaryDTO;
    }

    public DoctorSecretaryDTO fromDoctorSecretaryToDoctorDTO(DoctorSecretary doctorSecretary) {

        DoctorSecretaryDTO doctorSecretaryDTO = new DoctorSecretaryDTO();

        BeanUtils.copyProperties(doctorSecretary, doctorSecretaryDTO);
        doctorSecretaryDTO
                .setDoctor(userRequestMapper.fromUserRequestToUserRequestDTO(doctorSecretary.getDoctor()));

        return doctorSecretaryDTO;
    }

}
