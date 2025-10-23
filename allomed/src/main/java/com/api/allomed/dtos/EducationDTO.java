package com.api.allomed.dtos;

import lombok.Data;

@Data
public class EducationDTO {
    
    private Long id;
    private String title;
    private String awardedBy;
    private String yearCertified;
    private String remark;
}
