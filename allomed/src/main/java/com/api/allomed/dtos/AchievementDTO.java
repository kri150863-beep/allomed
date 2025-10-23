package com.api.allomed.dtos;

import lombok.Data;

@Data
public class AchievementDTO {
    
    private Long id;
    private String title;
    private String awardedBy;
    private String yearArchivement;
    private String remark;
}
