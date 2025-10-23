package com.api.allomed.services.interfaces;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.entities.FileProfile;
import com.api.allomed.enums.MediaEnum;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface FileProfileService {
        
    String storeFile(MultipartFile file, Long userId, MediaEnum media) throws UserNotFoundException, IOException;

    List<FileProfile> getFilesByuserId(Long userId) throws UserNotFoundException;
    
    ResponseEntity<Resource> getFileById(String path);
}
