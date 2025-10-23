package com.api.allomed.dtos;

import java.time.LocalTime;

import com.api.allomed.entities.Currency;
import com.api.allomed.enums.typeAppointmentEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class AvailabilityLandingDTO {

    private Long id;
    private LocalTime startTime;
    private LocalTime endTime;
    private typeAppointmentEnum typeAppointment;
    private Double fee;
    private Currency currency;

}
