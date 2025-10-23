package com.api.allomed.services.elasticsearch.syncDatas;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.api.allomed.documents.SpecialityDocument;
import com.api.allomed.entities.Speciality;
import com.api.allomed.helpers.Showlog;
import com.api.allomed.mappers.elasticsearch.SpecialityDocumentMapper;
import com.api.allomed.repository.SpecialityRepository;
import com.api.allomed.repositoryElasticsearch.SpecialityDocumentRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class SpecialitySyncService {

    private final SpecialityDocumentRepository specialityDocumentRepository;

    private final SpecialityRepository specialityRepository;

    private final SpecialityDocumentMapper specialityDocumentMapper;

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(1);

    public SpecialitySyncService(SpecialityDocumentRepository specialityDocumentRepository,
            SpecialityRepository specialityRepository,
            SpecialityDocumentMapper specialityDocumentMapper) {
        this.specialityDocumentRepository = specialityDocumentRepository;
        this.specialityRepository = specialityRepository;
        this.specialityDocumentMapper = specialityDocumentMapper;
    }

    @Scheduled(fixedRate = (60000 * 60 * 24 * 1)) // 86,400,000 ms = 24 hours // sec * min * hour * day
    public void syncSpeciality() {

        try {
            // Find roles updated since last sync
            List<Speciality> updatedSpecialities = specialityRepository.findByUpdatedAtAfter(lastSyncTime);
            System.out.println("---------Synced " + updatedSpecialities.size() + " Specialities to Elasticsearch. Last sync time: "
                    + lastSyncTime);

            if (!updatedSpecialities.isEmpty()) {

                List<SpecialityDocument> specialityDocuments = updatedSpecialities
                        .stream()
                        .map(specialityDocumentMapper::fromSpecialityToSpecialityDocument)
                        .toList();
                // Sync to Elasticsearch
                specialityDocumentRepository.saveAll(specialityDocuments);

                showlog("Synced {} Specialities to Elasticsearch. Last sync time: {}",
                        updatedSpecialities.size(), lastSyncTime);
            }
        } catch (Exception e) {
            showlog("Error during data sync to Elasticsearch", e);
        }
    }

    private void showlog(String message, Object... args) {
        Showlog.show(SpecialitySyncService.class, message, args);
    }

}
