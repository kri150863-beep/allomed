package com.api.allomed.dtos;

import java.time.LocalTime;

import com.api.allomed.entities.Currency;
import com.api.allomed.entities.Day;
import com.api.allomed.enums.typeAppointmentEnum;

import lombok.Data;

@Data
public class AvailabilityDTO {

    private Long id;
    private LocalTime startTime;
    private LocalTime endTime;
    private typeAppointmentEnum typeAppointment;
    private int maxAppointment;
    private Double fee;
    private Currency currency;
    private Day day;
    private LocationDTO location;
    
}
