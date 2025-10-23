package com.api.allomed.services.elasticsearch.syncDatas;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.api.allomed.documents.FileProfileDocument;
import com.api.allomed.entities.FileProfile;
import com.api.allomed.helpers.Showlog;
import com.api.allomed.mappers.elasticsearch.FileProfileDocumentMapper;
import com.api.allomed.repository.FileProfileRepository;
import com.api.allomed.repositoryElasticsearch.FileProfileDocumentRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class FileProfileSyncService {

    private final FileProfileDocumentRepository fileProfileDocumentRepository;

    private final FileProfileRepository fileProfileRepository;

    private final FileProfileDocumentMapper fileProfileDocumentMapper;

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(1);

    public FileProfileSyncService(FileProfileDocumentRepository fileProfileDocumentRepository,
            FileProfileRepository fileProfileRepository,
            FileProfileDocumentMapper fileProfileDocumentMapper) {
        this.fileProfileDocumentRepository = fileProfileDocumentRepository;
        this.fileProfileRepository = fileProfileRepository;
        this.fileProfileDocumentMapper = fileProfileDocumentMapper;
    }

    @Scheduled(fixedRate = (60000 * 60 * 24 * 1)) // 86,400,000 ms = 24 hours // sec * min * hour * day
    public void syncFileProfile() {

        try {
            // Find roles updated since last sync
            List<FileProfile> updatedFileProfiles = fileProfileRepository.findByUpdatedAtAfter(lastSyncTime);
            System.out.println("---------Synced " + updatedFileProfiles.size() + " FileProfiles to Elasticsearch. Last sync time: "
                    + lastSyncTime);

            if (!updatedFileProfiles.isEmpty()) {

                List<FileProfileDocument> fileProfileDocuments = updatedFileProfiles
                        .stream()
                        .map(fileProfileDocumentMapper::fromFileProfileToFileProfileDocument)
                        .toList();
                // Sync to Elasticsearch
                fileProfileDocumentRepository.saveAll(fileProfileDocuments);

                showlog("Synced {} FileProfiles to Elasticsearch. Last sync time: {}",
                        updatedFileProfiles.size(), lastSyncTime);
            }
        } catch (Exception e) {
            showlog("Error during data sync to Elasticsearch", e);
        }
    }

    private void showlog(String message, Object... args) {
        Showlog.show(FileProfileSyncService.class, message, args);
    }

}
