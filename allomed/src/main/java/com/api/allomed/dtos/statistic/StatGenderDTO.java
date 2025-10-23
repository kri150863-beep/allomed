package com.api.allomed.dtos.statistic;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatGenderDTO {
    private Long male_patients;
    private Long female_patients;
    private Long child_patients;
}
