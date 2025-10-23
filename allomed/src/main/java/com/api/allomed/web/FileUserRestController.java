
package com.api.allomed.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;

import com.api.allomed.dtos.FileNode;
import com.api.allomed.messages.UploadResponse;
import com.api.allomed.services.interfaces.FileUserService;

@RestController
@RequestMapping("/file-user")
public class FileUserRestController {

    private final FileUserService fileUserService;

    public FileUserRestController(FileUserService fileUserService) {
        this.fileUserService = fileUserService;
    }

    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> uploadFile(
            @RequestParam MultipartFile file,
            @RequestParam String path,
            @RequestParam Long userId) {
        return fileUserService.storeFile(file, path, userId);
    }

    @PostMapping("/folder")
    public ResponseEntity<UploadResponse> createFolder(
            @RequestParam String path,
            @RequestParam Long userId) {
        return fileUserService.createFolder(path, userId);
    }

    @GetMapping("/tree/{user_id}")
    public ResponseEntity<FileNode> getFileTree(
            @PathVariable Long user_id,
            @RequestParam String path,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return fileUserService.getFileTree(user_id, path, page, size);
    }

    @PutMapping("/file/rename")
    public ResponseEntity<FileNode> renameFile(
            @RequestParam Long userId,
            @RequestParam String path,
            @RequestParam String newName) {
        return fileUserService.renameFile(userId, path, newName);
    }

    @PutMapping("/folder/rename")
    public ResponseEntity<FileNode> renameFolder(
            @RequestParam Long userId,
            @RequestParam String path,
            @RequestParam String newName) {
        return fileUserService.renameFolder(userId, path, newName);
    }

    @GetMapping("/total-size/{userId}")
    public ResponseEntity<Map<String, Object>> getTotalSize(@PathVariable Long userId) {
        long totalSize = fileUserService.getTotalSizeForUser(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalSize", totalSize); // in bytes
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam String path) {
        return fileUserService.downloadFile(path);
    }

    @DeleteMapping("/file/delete")
    public ResponseEntity<Map<String, String>> deleteFile(
            @RequestParam Long userId,
            @RequestParam String path) {
        String res = fileUserService.deleteFile(userId, path);

        Map<String, String> response = new HashMap<>();
        response.put("message", res);
        response.put("path", path);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/folder/delete")
    public ResponseEntity<Map<String, String>> deleteFolder(
            @RequestParam Long userId,
            @RequestParam String path) {
        try {
            String message = fileUserService.deleteFolder(userId, path);
            Map<String, String> response = new HashMap<>();
            response.put("message", message);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/starred/{userId}")
    public Page<FileNode> getStarredFiles(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return fileUserService.getStarredFiles(userId, page, size);
    }

    @PostMapping("setStarred/{id}")
    public ResponseEntity<Map<String, String>> setStarred(@PathVariable Long id) {
        String message = fileUserService.setStarred(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/file/softdelete/{id}")
    public ResponseEntity<Map<String, String>> softDeleteFile(@PathVariable Long id) {
        String message = fileUserService.softDeleteFileById(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/file/restore/{id}")
    public ResponseEntity<Map<String, String>> restoreFile(@PathVariable Long id) {
        String message = fileUserService.restoreFileById(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tree/deleted/{userId}")
    public Page<FileNode> deletedFileTree(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return fileUserService.getDeletedFileTree(userId, page, size);
    }

    @PutMapping("/folder/softdelete/{userId}")
    public ResponseEntity<Map<String, String>> SoftdeleteFolderById(
            @PathVariable Long userId,
            @RequestParam String path) {
        String message = fileUserService.SoftdeleteFolderById(userId, path);
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

}
