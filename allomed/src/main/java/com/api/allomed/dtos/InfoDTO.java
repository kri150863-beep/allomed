package com.api.allomed.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InfoDTO {
    
    private String icon;
    private long value;
    private long current;
    private String title;
    private String description;
}
