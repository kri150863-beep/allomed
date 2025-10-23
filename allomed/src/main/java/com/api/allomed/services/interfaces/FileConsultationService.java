package com.api.allomed.services.interfaces;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.dtos.FileConsultationDTO;
import com.api.allomed.exceptions.ConsultationNotFoundException;

public interface FileConsultationService {

    List<FileConsultationDTO> getFilesByConsultationId(Long consultationId);

    String storeFile(MultipartFile file, Long consultationId) throws ConsultationNotFoundException, IOException;

    ResponseEntity<Resource> downloadFile(String path);

    String deleteFile(Long fileConsultationId);
}
