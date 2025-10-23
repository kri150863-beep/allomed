package com.api.allomed.dtos.statistic;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatAppointmentsDTO {
    
    private Long app_today;
    private Long app_new;
    private Long app_total;
}
