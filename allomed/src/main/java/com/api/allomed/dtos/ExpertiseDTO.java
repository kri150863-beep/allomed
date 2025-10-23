package com.api.allomed.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class ExpertiseDTO {
    
    private Long id;
    private String name;
    private String description;
}
