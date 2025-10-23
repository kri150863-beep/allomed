package com.api.allomed.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.dtos.FileConsultationDTO;
import com.api.allomed.exceptions.ConsultationNotFoundException;
import com.api.allomed.services.interfaces.FileConsultationService;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/file-consultation")
public class FileConsultationRestController {

    private final FileConsultationService fileConsultationService;

    public FileConsultationRestController(FileConsultationService fileConsultationService) {
        this.fileConsultationService = fileConsultationService;
    }

    @GetMapping("/all/{consultationId}")
    public List<FileConsultationDTO> getFilesByConsultation(@PathVariable Long consultationId) {
        return fileConsultationService.getFilesByConsultationId(consultationId);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam MultipartFile file,
            @RequestParam Long consultationId) throws ConsultationNotFoundException, IOException {
        String res = fileConsultationService.storeFile(file, consultationId);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam String path) {
        return fileConsultationService.downloadFile(path);
    }

    @DeleteMapping("/{fileConsultationId}")
    public ResponseEntity<Map<String, String>> deleteFile(
            @PathVariable Long fileConsultationId) {
        String res = fileConsultationService.deleteFile(fileConsultationId);

        Map<String, String> response = new HashMap<>();
        response.put("message", res);
        return ResponseEntity.ok(response);
    }

}
