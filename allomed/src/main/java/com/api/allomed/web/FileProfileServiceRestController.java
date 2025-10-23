package com.api.allomed.web;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.entities.FileProfile;
import com.api.allomed.enums.MediaEnum;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.FileProfileService;

@RestController
@RequestMapping("/file-profile")
public class FileProfileServiceRestController {

    private final FileProfileService fileProfileService;

    public FileProfileServiceRestController(FileProfileService fileProfileService) {
        this.fileProfileService = fileProfileService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam MultipartFile file,
            @RequestParam Long userId,
            @RequestParam MediaEnum media) throws UserNotFoundException, IOException {
        String res = fileProfileService.storeFile(file, userId, media);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

    @GetMapping("/{userId}")
    public List<FileProfile> getFilesByConsultation(@PathVariable Long userId) {
        return fileProfileService.getFilesByuserId(userId);
    }

    @GetMapping("/get")
    public ResponseEntity<Resource> getFile(@RequestParam String path) {
        return fileProfileService.getFileById(path);
    }
}
