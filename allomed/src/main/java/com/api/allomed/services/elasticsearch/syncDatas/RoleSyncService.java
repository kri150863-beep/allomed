package com.api.allomed.services.elasticsearch.syncDatas;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.api.allomed.documents.RoleDocument;
import com.api.allomed.entities.Role;
import com.api.allomed.helpers.Showlog;
import com.api.allomed.mappers.elasticsearch.RoleDocumentMapper;
import com.api.allomed.repository.RoleRepository;
import com.api.allomed.repositoryElasticsearch.RoleDocumentRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class RoleSyncService {

    private final RoleDocumentRepository roleDocumentRepository;

    private final RoleRepository roleRepository;

    private final RoleDocumentMapper roleDocumentMapper;

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(1);

    public RoleSyncService(RoleDocumentRepository roleDocumentRepository, RoleRepository roleRepository,
            RoleDocumentMapper roleDocumentMapper) {
        this.roleDocumentRepository = roleDocumentRepository;
        this.roleRepository = roleRepository;
        this.roleDocumentMapper = roleDocumentMapper;
    }

    @Scheduled(fixedRate = (60000 * 60 * 24 * 1)) // 86,400,000 ms = 24 hours // sec * min * hour * day
    public void syncRole() {

        try {
            // Find roles updated since last sync
            List<Role> updatedRoles = roleRepository.findByUpdatedAtAfter(lastSyncTime);
            System.out.println("---------Synced " + updatedRoles.size() + " roles to Elasticsearch. Last sync time: " + lastSyncTime);

            if (!updatedRoles.isEmpty()) {

                List<RoleDocument> roleDocuments = updatedRoles
                        .stream()
                        .map(roleDocumentMapper::fromRoleToRoleDocument)
                        .toList();
                // Sync to Elasticsearch
                roleDocumentRepository.saveAll(roleDocuments);

                showlog("Synced {} roles to Elasticsearch. Last sync time: {}",
                        updatedRoles.size(), lastSyncTime);
            }
        } catch (Exception e) {
            showlog("Error during data sync to Elasticsearch", e);
        }
    }

    private void showlog(String message, Object... args) {
        Showlog.show(RoleSyncService.class, message, args);
    }

}
