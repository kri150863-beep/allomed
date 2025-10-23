package com.api.allomed.dtos;

import java.util.Date;

import lombok.Data;

@Data
public class FileConsultationDTO {
    
    private Long id;
    private String name;
    private String type;
    private Long size;
    private String path;
    private Boolean isStarred;

    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

}
