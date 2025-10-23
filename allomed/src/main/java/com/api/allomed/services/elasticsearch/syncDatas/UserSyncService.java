package com.api.allomed.services.elasticsearch.syncDatas;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.api.allomed.documents.UserDocument;
import com.api.allomed.entities.User;
import com.api.allomed.helpers.Showlog;
import com.api.allomed.mappers.elasticsearch.UserDocumentMapper;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.repositoryElasticsearch.UserDocumentRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class UserSyncService {

    private final UserDocumentRepository userDocumentRepository;

    private final UserRepository userRepository;

    private final UserDocumentMapper userDocumentMapper;

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(1);

    public UserSyncService(UserDocumentRepository userDocumentRepository, UserRepository userRepository,
            UserDocumentMapper userDocumentMapper) {
        this.userDocumentRepository = userDocumentRepository;
        this.userRepository = userRepository;
        this.userDocumentMapper = userDocumentMapper;
    }

    @Scheduled(fixedRate = (60000 * 60 * 24 * 1)) // 86,400,000 ms = 24 hours // sec * min * hour * day
    public void syncUser() {

        try {
            // Find users updated since last sync
            List<User> updatedUsers = userRepository.findByUpdatedAtAfter(lastSyncTime);
            System.out.println("---------Synced " + updatedUsers.size() + " Users to Elasticsearch. Last sync time: "
                    + lastSyncTime);

            if (!updatedUsers.isEmpty()) {

                List<UserDocument> userDocuments = updatedUsers
                        .stream()
                        .map(userDocumentMapper::fromUserToUserDocument)
                        .toList();
                // Sync to Elasticsearch
                userDocumentRepository.saveAll(userDocuments);

                showlog("Synced {} users to Elasticsearch. Last sync time: {}",
                        updatedUsers.size(), lastSyncTime);
            }
        } catch (Exception e) {
            showlog("Error during data sync to Elasticsearch", e);
        }
    }

    private void showlog(String message, Object... args) {
        Showlog.show(UserSyncService.class, message, args);
    }

}
