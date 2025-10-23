package com.api.allomed.dtos;

import java.util.Date;

import com.api.allomed.dtos.users.UserRequestDTO;

import lombok.Data;

@Data
public class AppointmentDTO {
    
    private Long id;

    private Double fee;
    private String currency;
    private String typeAppointment;
    private String statusAppointment;

    private String reasonApplication;
    private String reasonCancellation;
    private String reasonRejection;

    private Date startTime;
    private Date endTime;

    private Long availabilityId;
    private LocationDTO location;
    private UserRequestDTO applicant;
    private UserRequestDTO provider;

}
