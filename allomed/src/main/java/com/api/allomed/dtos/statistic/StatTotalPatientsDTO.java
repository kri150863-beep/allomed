package com.api.allomed.dtos.statistic;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatTotalPatientsDTO {
    
    private Long total_patients;
    private Long new_patients;
    private Long old_patients;
}
