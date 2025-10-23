package com.api.allomed.dtos;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FileNode {
    private Long id;
    private Long userId;
    private String name;
    private String path;
    private boolean isDirectory;
    private List<FileNode> children;

    private String type;
    private Long size;
    private Boolean isStarred;

    private Date createdAt;
    private Date updatedAt;

    private Integer totalChildren;
    private Integer totalPages;
    private Integer number;
    private Integer pageSize;

}
