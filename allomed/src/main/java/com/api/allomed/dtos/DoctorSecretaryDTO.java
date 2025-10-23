package com.api.allomed.dtos;

import java.util.Date;

import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.enums.StatutDoctorSecretaryEnum;

import lombok.Data;

@Data
public class DoctorSecretaryDTO {

    private Long id;
    private StatutDoctorSecretaryEnum status;
    private UserRequestDTO doctor;
    private UserRequestDTO secretary;
    private Date createdAt;
    private Date updatedAt;
}
