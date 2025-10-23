package com.api.allomed.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.configs.AppConfig;
import com.api.allomed.entities.FileProfile;
import com.api.allomed.entities.User;
import com.api.allomed.enums.MediaEnum;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.UserRequestMapper;
import com.api.allomed.repository.FileProfileRepository;
import com.api.allomed.services.interfaces.FileProfileService;
import com.api.allomed.services.interfaces.UserService;
import com.api.allomed.utils.FilenameUtils;

import jakarta.annotation.PostConstruct;

@Service
public class FileProfileServiceImpl implements FileProfileService {

    private final AppConfig appConfig;

    private String BASE_DIR;

    public FileProfileServiceImpl(AppConfig appConfig, FileProfileRepository fileProfileRepository, UserService userService, UserRequestMapper userRequestMapper) {
        this.appConfig = appConfig;
        this.fileProfileRepository = fileProfileRepository;
        this.userService = userService;
        this.userRequestMapper = userRequestMapper;
    }

    @PostConstruct
    public void init() {
        BASE_DIR = appConfig.getBaseDir() + "/allomed";
    }

    private final FileProfileRepository fileProfileRepository;

    private final UserService userService;

    private final UserRequestMapper userRequestMapper;

    @Override
    public String storeFile(MultipartFile file, Long userId, MediaEnum media)
            throws UserNotFoundException {

        try {
            String relativePath = appConfig.getPaths().get("PROFILE_IMAGE_PATH") + userId;
            Path fullPath = Path.of(BASE_DIR, relativePath);
            // Crée le répertoire si exist pas
            if (!Files.exists(fullPath)) {
                Files.createDirectories(fullPath);
            }

            // Generate a new filename with timestamp
            String originalFilename = file.getOriginalFilename();
            String extension = "";

            assert originalFilename != null;
            @SuppressWarnings("null")
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalFilename.substring(dotIndex);
            }

            String timestamp = String.valueOf(System.currentTimeMillis());
            String newFilename = "file_" + timestamp + extension;

            // Save file with new name
            Path filePath = fullPath.resolve(newFilename);
            file.transferTo(filePath.toFile());

            // Store path for DB
            String dbPath = relativePath + "/" + newFilename;
            FileProfile entity = new FileProfile();

            entity.setName(file.getOriginalFilename());
            entity.setType(FilenameUtils.getFileType(file.getOriginalFilename()).toLowerCase());
            entity.setPath(dbPath);
            entity.setSize(file.getSize());
            entity.setCreatedAt(new Date());
            entity.setUpdatedAt(new Date());
            entity.setMedia(media);

            User user = userRequestMapper.fromUserRequestDTOToUser(userService.findUserById(userId));
            entity.setUser(user);

            fileProfileRepository.save(entity);
            return "File save successfully !";

        } catch (IOException e) {
            throw new RuntimeException("Error while creating file", e);
        }
    }

    @Override
    public List<FileProfile> getFilesByuserId(Long userId) throws UserNotFoundException {
        User user = userRequestMapper.fromUserRequestDTOToUser(userService.findUserById(userId));
        return fileProfileRepository.findByUser(user.getId());
    }

    @Override
    public ResponseEntity<Resource> getFileById(String path) {

        try {
            Path fullPath = getFullPath(appConfig.getPaths().get("ROOT_PATH") + path);
            Resource resource = loadFileAsResource(path);
            String contentType = getContentType(fullPath);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    public Resource loadFileAsResource(String path) throws IOException {
        Path filePath = Path.of(BASE_DIR).resolve(path).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists()) {
            return resource;
        } else {
            throw new IOException("File not found");
        }
    }

    public String getContentType(Path filePath) throws IOException {
        String contentType = Files.probeContentType(filePath);
        return contentType != null ? contentType : "application/octet-stream";
    }

    public Path getFullPath(String path) {
        return Path.of(BASE_DIR).resolve(path).normalize();
    }
}
