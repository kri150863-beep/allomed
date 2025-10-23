package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.FileNode;
import com.api.allomed.entities.FileUser;

@Component
public class FileUserMapper {
    
    public FileNode fromFileUserToFileNode(FileUser fileUser) {

        FileNode fileNode = new FileNode();
        BeanUtils.copyProperties(fileUser, fileNode);
        return fileNode;
    }
}
