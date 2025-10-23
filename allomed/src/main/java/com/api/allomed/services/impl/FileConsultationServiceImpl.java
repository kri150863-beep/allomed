package com.api.allomed.services.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.FileHelpers;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.configs.AppConfig;
import com.api.allomed.dtos.ConsultationDTO;
import com.api.allomed.dtos.FileConsultationDTO;
import com.api.allomed.entities.FileConsultation;
import com.api.allomed.exceptions.ConsultationNotFoundException;
import com.api.allomed.mappers.ConsultationMapper;
import com.api.allomed.mappers.FileConsultationMapper;
import com.api.allomed.repository.FileConsultationRepositorys;
import com.api.allomed.services.interfaces.ConsultationService;
import com.api.allomed.services.interfaces.FileConsultationService;
import com.api.allomed.utils.FilenameUtils;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

@Service
public class FileConsultationServiceImpl implements FileConsultationService {

    private final AppConfig appConfig;
    private String BASE_DIR;

    private final ConsultationService consultationService;

    private final FileConsultationRepositorys fileConsultationRepositorys;

    private final ConsultationMapper consultationMapper;

    private final FileConsultationMapper fileConsultationMapper;

    private  final FileHelpers fileHelpers;

    public FileConsultationServiceImpl(
            AppConfig appConfig, ConsultationService consultationService, FileConsultationRepositorys fileConsultationRepositorys,
            ConsultationMapper consultationMapper, FileConsultationMapper fileConsultationMapper, FileHelpers fileHelpers
    ) {
        this.appConfig = appConfig;
        this.consultationService = consultationService;
        this.fileConsultationRepositorys = fileConsultationRepositorys;
        this.consultationMapper = consultationMapper;
        this.fileConsultationMapper = fileConsultationMapper;
        this.fileHelpers = fileHelpers;
    }

    @PostConstruct
    public void init() {
        BASE_DIR = appConfig.getBaseDir() + "/allomed";
    }

    @Transactional
    public List<FileConsultationDTO> getFilesByConsultationId(Long consultationId) {

        List<FileConsultation> fileConsultations = fileConsultationRepositorys
                .findFilesByConsultationId(consultationId);

        return fileConsultations.stream()
                .map(fileConsultationMapper::fromFileConsultationToFileConsultationDTO)
                .toList();
    }

    @Override
    public String storeFile(MultipartFile file, Long consultationId) throws ConsultationNotFoundException {
        try {

            String relativePath = appConfig.getPaths().get("CONSULTATION_PATH") + consultationId;
            Path fullPath = Path.of(BASE_DIR, relativePath);
            // Crée le répertoire exist pas
            if (!Files.exists(fullPath)) {
                Files.createDirectories(fullPath);
            }

            // Generate a new filename with timestamp
            String originalFilename = file.getOriginalFilename();
            String extension = "";

            assert originalFilename != null;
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
            FileConsultation entity = new FileConsultation();

            entity.setName(file.getOriginalFilename());
            entity.setType(FilenameUtils.getFileType(file.getOriginalFilename()).toLowerCase());
            entity.setPath(dbPath);
            entity.setSize(file.getSize());
            entity.setCreatedAt(new Date());
            entity.setUpdatedAt(new Date());
            entity.setIsStarred(false);

            ConsultationDTO consultationDTO = consultationService.getById(consultationId);
            entity.setConsultation(consultationMapper.fromConsultationDTOToConsultation(consultationDTO));

            fileConsultationRepositorys.save(entity);
            return "File save successfully !";
        } catch (IOException e) {
            throw new RuntimeException("Error while creating file", e);
        }
    }

    @Override
    public ResponseEntity<Resource> downloadFile(String path) {
        return fileHelpers.getResourceResponseEntity(path, BASE_DIR);
    }

    @Override
    public String deleteFile(Long fileConsultationId) {
        // 1. Find the file in the DB
        FileConsultation file = fileConsultationRepositorys.findById(fileConsultationId)
                .orElseThrow(() -> new RuntimeException("File not found in database"));
        // 2. Create full disk path
        File diskFile = new File(BASE_DIR + File.separator + file.getPath());
        // 3. Delete from disk
        if (diskFile.exists()) {
            if (!diskFile.delete()) {
                throw new RuntimeException("Failed to delete file from disk");
            }
        } else {
            System.out.println("File does not exist on disk: " + diskFile.getAbsolutePath());
        }
        // 4. Delete from database
        fileConsultationRepositorys.delete(file);
        return "File deleted successfully";
    }
}
