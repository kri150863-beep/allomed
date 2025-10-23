package com.api.allomed.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class ExperienceDTO {
    
    private Long id;
    private String title;
    private String organisation;
    private String img;
    private String fromDate;
    private String tillDate;
    private String remark;
}
