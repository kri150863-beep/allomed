package com.api.allomed.helpers;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class FileHelpers {

    public ResponseEntity<Resource> getResourceResponseEntity(String path, String baseDir) {
        try {
            Path filePath = Path.of(baseDir, path).normalize();
            if (!Files.exists(filePath)) {
                throw new FileNotFoundException("File not found: " + filePath.toAbsolutePath());
            }
            Resource resource = new UrlResource(filePath.toUri());
            String contentType = Files.probeContentType(filePath);
            contentType = contentType != null ? contentType : "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filePath.getFileName() + "\"")
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("Could not download the file: " + e.getMessage());
        }
    }

    public static String generateUniqueFilename(String originalFilename) {
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }
        return "file_" + System.currentTimeMillis() + extension;
    }
}
