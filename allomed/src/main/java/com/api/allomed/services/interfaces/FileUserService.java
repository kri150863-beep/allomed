package com.api.allomed.services.interfaces;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.dtos.FileNode;
import com.api.allomed.messages.UploadResponse;

public interface FileUserService {

    ResponseEntity<UploadResponse> storeFile(MultipartFile file, String relativePath, Long userId);

    ResponseEntity<UploadResponse> createFolder(String relativePath, Long userId);

    ResponseEntity<FileNode> getFileTree(Long user_id, String path, int page, int size);

    ResponseEntity<FileNode> renameFile(Long userId, String currentPath, String newName);

    long getTotalSizeForUser(Long userId);

    ResponseEntity<Resource> downloadFile(String path);

    String deleteFile(Long userId, String path);

    String deleteFolder(Long userId, String path);

    ResponseEntity<FileNode> renameFolder(Long userId, String currentPath, String newName);

    Page<FileNode> getStarredFiles(Long userId, int page, int size);

    String setStarred(Long id);

    String softDeleteFileById(Long id);

    String restoreFileById(Long id);

    Page<FileNode> getDeletedFileTree(Long user_id, int page, int size);

    String SoftdeleteFolderById(Long userId, String path);

}
