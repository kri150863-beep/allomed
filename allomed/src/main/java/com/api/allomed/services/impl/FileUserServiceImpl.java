package com.api.allomed.services.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import com.api.allomed.helpers.FileHelpers;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.api.allomed.configs.AppConfig;
import com.api.allomed.dtos.FileNode;
import com.api.allomed.entities.FileUser;
import com.api.allomed.entities.User;
import com.api.allomed.mappers.FileUserMapper;
import com.api.allomed.mappers.UserRequestMapper;
import com.api.allomed.messages.UploadResponse;
import com.api.allomed.repository.FileUserRepository;
import com.api.allomed.services.interfaces.FileUserService;
import com.api.allomed.services.interfaces.UserService;
import com.api.allomed.utils.FilenameUtils;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

@Service
public class FileUserServiceImpl implements FileUserService {

    @PostConstruct
    public void init() {
        BASE_DIR = appConfig.getBaseDir();
    }

    private final AppConfig appConfig;
    private String BASE_DIR;

    private final FileUserRepository fileUserRepository;

    private final UserService userService;

    private final FileUserMapper fileUserMapper;

    private final UserRequestMapper userRequestMapper;

    private final FileHelpers fileHelpers;

    public FileUserServiceImpl(
            AppConfig appConfig, FileUserRepository fileUserRepository, UserService userService,
            FileUserMapper fileUserMapper, UserRequestMapper userRequestMapper, FileHelpers fileHelpers
    ) {
        this.appConfig = appConfig;
        this.fileUserRepository = fileUserRepository;
        this.userService = userService;
        this.fileUserMapper = fileUserMapper;
        this.userRequestMapper = userRequestMapper;
        this.fileHelpers = fileHelpers;
    }

    @Override
    public ResponseEntity<UploadResponse> storeFile(MultipartFile file, String relativePath, Long userId) {
        try {

            relativePath = (relativePath == null || relativePath.isEmpty())
                    ? appConfig.getPaths().get("ROOT_PATH")
                    : appConfig.getPaths().get("ROOT_PATH") + "/" + relativePath;
            Path fullPath = Path.of(BASE_DIR, relativePath);

            // Crée le répertoire si exist pas
            if (!Files.exists(fullPath)) {
                Files.createDirectories(fullPath);
            }

            Path filePath = fullPath.resolve(Objects.requireNonNull(file.getOriginalFilename()));
            file.transferTo(filePath.toFile());

            String dbPath = relativePath + "/" + file.getOriginalFilename();
            FileUser entity = new FileUser();

            Optional<FileUser> existing = fileUserRepository.findByPathAndUserIdAndDeletedAtIsNull(dbPath, userId);
            if (existing.isPresent() && !existing.get().isDirectory()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new UploadResponse(409, "File already exists!"));
            }

            entity.setName(file.getOriginalFilename());
            entity.setType(FilenameUtils.getFileType(file.getOriginalFilename()).toLowerCase());
            entity.setPath(dbPath);
            entity.setDirectory(false);
            entity.setSize(file.getSize());
            entity.setCreatedAt(new Date());
            entity.setUpdatedAt(new Date());
            entity.setIsStarred(false);

            User user = userRequestMapper.fromUserRequestDTOToUser(userService.findUserById(userId));
            entity.setUser(user);
            // fileUserRepository.findByPath(relativePath).ifPresent(entity::setParent);
            fileUserRepository.save(entity);

            return ResponseEntity.ok(new UploadResponse(200, "File save Successfully !"));
        } catch (IOException e) {
            throw new RuntimeException("Error while creating file", e);
        }
    }

    @Override
    public ResponseEntity<UploadResponse> createFolder(String relativePath, Long userId) {

        relativePath = appConfig.getPaths().get("ROOT_PATH") + "/" + relativePath;
        Path folderPath = Path.of(BASE_DIR, relativePath);

        // Check if folder already exists in DB
        Optional<FileUser> existing = fileUserRepository.findByPathAndUserIdAndDeletedAtIsNull(relativePath, userId);
        if (existing.isPresent() && existing.get().isDirectory()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new UploadResponse(409, "Folder already exists!"));
        }

        // Create folder on disk if it doesn't exist
        try {
            Files.createDirectories(folderPath); // Safe to call even if exists
        } catch (IOException e) {
            throw new RuntimeException("Could not create folder on disk", e);
        }

        // Create and save folder entity
        FileUser folder = new FileUser();
        folder.setName(folderPath.getFileName().toString());
        folder.setPath(relativePath);
        folder.setType("folder");
        folder.setDirectory(true);
        folder.setCreatedAt(new Date());
        folder.setIsStarred(false);

        User user = userRequestMapper.fromUserRequestDTOToUser(userService.findUserById(userId));
        folder.setUser(user);

        fileUserRepository.save(folder);
        return ResponseEntity.ok(new UploadResponse(200, "Folder created successfully!"));
    }

    @Override
    public ResponseEntity<FileNode> getFileTree(Long user_id, String path, int page, int size) {
        List<FileUser> allSubItems = fileUserRepository.findByPathStartingWithAndUserIdAndDeletedAtIsNull(
                path + "/", user_id);

        FileNode rootNode = new FileNode();
        rootNode.setName(getLastSegment(path));
        rootNode.setPath(path);
        rootNode.setDirectory(true);
        rootNode.setChildren(new ArrayList<>());

        Set<String> seenNames = new HashSet<>();
        List<FileNode> allChildren = new ArrayList<>();

        for (FileUser item : allSubItems) {
            String relative = item.getPath().substring(path.length() + 1);
            if (relative.isEmpty())
                continue;

            String[] parts = relative.split("/");
            if (parts.length == 1) {
                if (seenNames.add(parts[0])) {
                    FileNode childNode = buildFileNode(item);
                    allChildren.add(childNode);
                }
            } else if (parts.length >= 2) {
                String folderName = parts[0];
                String virtualPath = path + "/" + folderName;
                if (seenNames.add(folderName)) {
                    FileNode folderNode = new FileNode();
                    folderNode.setId(item.getId());
                    folderNode.setName(folderName);
                    folderNode.setPath(virtualPath);
                    folderNode.setUpdatedAt(item.getUpdatedAt() != null ? item.getUpdatedAt() : item.getCreatedAt());
                    folderNode.setDirectory(true);
                    folderNode.setChildren(new ArrayList<>());
                    allChildren.add(folderNode);
                }
            }
        }

        int totalChildren = allChildren.size();
        int totalPages = (int) Math.ceil((double) totalChildren / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalChildren);

        if (fromIndex >= totalChildren) {
            rootNode.setChildren(Collections.emptyList());
        } else {
            rootNode.setChildren(allChildren.subList(fromIndex, toIndex));
        }

        // Add metadata
        rootNode.setTotalChildren(totalChildren);
        rootNode.setTotalPages(totalPages);
        rootNode.setNumber(page);
        rootNode.setPageSize(size);

        return ResponseEntity.ok(rootNode);
    }

    private FileNode buildFileNode(FileUser item) {
        FileNode node = new FileNode();
        node.setId(item.getId());
        node.setName(item.getName());
        node.setPath(item.getPath());
        node.setUpdatedAt(item.getUpdatedAt() != null ? item.getUpdatedAt() : item.getCreatedAt());
        node.setDirectory(item.isDirectory());

        if (!item.isDirectory()) {
            node.setSize(item.getSize());
            node.setType(item.getType());
            node.setIsStarred(item.getIsStarred());
        } else {
            node.setChildren(new ArrayList<>());
        }

        return node;
    }

    private String getLastSegment(String path) {
        String[] parts = path.split("/");
        return parts.length > 0 ? parts[parts.length - 1] : path;
    }

    public long getTotalSizeForUser(Long userId) {
        Long totalSize = fileUserRepository.getTotalSizeByUserId(userId);
        return totalSize != null ? totalSize : 0L;
    }

    @Override
    public ResponseEntity<Resource> downloadFile(String path) {
        return fileHelpers.getResourceResponseEntity(path, BASE_DIR);
    }

    @Override
    public String deleteFile(Long userId, String path) {
        // 1. Find the file in the DB
        FileUser file = fileUserRepository.findByUserIdAndPath(userId, path)
                .orElseThrow(() -> new RuntimeException("File not found in database"));
        // 2. Create full disk path
        File diskFile = new File(BASE_DIR + File.separator + path);
        // 3. Delete from disk
        if (diskFile.exists()) {
            if (!diskFile.delete()) {
                throw new RuntimeException("Failed to delete file from disk");
            }
        } else {
            System.out.println("File does not exist on disk: " + diskFile.getAbsolutePath());
        }
        // 4. Delete from database
        fileUserRepository.delete(file);
        return "File deleted successfully";
    }

    @Override
    public String deleteFolder(Long userId, String folderPath) {
        // Clean trailing slash (just in case)
        if (folderPath.endsWith("/")) {
            folderPath = folderPath.substring(0, folderPath.length() - 1);
        }
        // Match both the folder and all files inside it (start with "folderPath")
        List<FileUser> filesToDelete = fileUserRepository
                .findAllByUserIdAndPathStartingWith(userId, folderPath);

        if (filesToDelete.isEmpty()) {
            throw new RuntimeException("No file or folder found under: " + folderPath);
        }

        for (FileUser file : filesToDelete) {
            File diskFile = new File(BASE_DIR + File.separator + file.getPath());
            if (diskFile.exists()) {
                if (!diskFile.delete()) {
                    System.err.println("Failed to delete: " + diskFile.getAbsolutePath());
                }
            }
            fileUserRepository.delete(file);
        }

        // Also attempt to delete the directory itself if it exists
        File folder = new File(BASE_DIR + File.separator + folderPath);
        if (folder.exists() && folder.isDirectory()) {
            //noinspection ResultOfMethodCallIgnored
            folder.delete();// will fail silently if not empty
        }
        return "Folder and its contents deleted successfully.";
    }

    @Transactional
    public String softDeleteFileById(Long id) {
        fileUserRepository.softDeleteFileById(id);
        return "File deleted successfully";
    }
    @Transactional
    public String restoreFileById(Long id) {
        FileUser file = fileUserRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        file.setDeletedAt(null);
        file.setUpdatedAt(new Date());
        fileUserRepository.save(file);
        return "File restored successfully";
    }

    @Override
    public ResponseEntity<FileNode> renameFile(Long userId, String currentPath, String newName) {

        FileUser file = fileUserRepository.findByUserIdAndPathAndDeletedAtIsNull(userId, currentPath)
                .orElseThrow(() -> new RuntimeException("File not found"));
        String uploadRoot = BASE_DIR;
        File oldFile = new File(uploadRoot + File.separator + currentPath);

        if (!oldFile.exists()) {
            throw new RuntimeException("Original file not found on disk");
        }
        // Extract parent path
        String parentPath = currentPath.contains("/")
                ? currentPath.substring(0, currentPath.lastIndexOf("/"))
                : "";
        // Get file extension
        //extension = "";
        if (!file.isDirectory() && currentPath.contains(".")) {
            String extension = currentPath.substring(currentPath.lastIndexOf("."));
            if (!newName.endsWith(extension)) {
                newName += extension;
            }
        }
        // Build new path
        String newPath = parentPath.isEmpty() ? newName : parentPath + "/" + newName;
        File newFile = new File(uploadRoot + File.separator + newPath);

        if (!oldFile.renameTo(newFile)) {
            throw new RuntimeException("Failed to rename file on disk");
        }

        file.setName(newName);
        file.setPath(newPath);
        file.setUpdatedAt(new Date());
        fileUserRepository.save(file);

        FileNode node = new FileNode();
        node.setName(newName);
        node.setPath(newPath);
        node.setDirectory(file.isDirectory());

        return ResponseEntity.ok(node);
    }

    @Override
    public ResponseEntity<FileNode> renameFolder(Long userId, String currentPath, String newName) {
        // 1. Fetch all entries starting with currentPath
        List<FileUser> filesToUpdate = fileUserRepository.findAllByUserIdAndPathStartingWith(userId,
                currentPath);

        if (filesToUpdate.isEmpty()) {
            throw new RuntimeException("Folder not found in database");
        }

        // 2. Extract parent path and build newPath
        String parentPath = currentPath.contains("/") ? currentPath.substring(0, currentPath.lastIndexOf("/")) : "";
        String newPath = parentPath.isEmpty() ? newName : parentPath + "/" + newName;

        String oldFolderAbsolutePath = BASE_DIR + File.separator + currentPath.replace("/", File.separator);
        String newFolderAbsolutePath = BASE_DIR + File.separator + newPath.replace("/", File.separator);

        File oldFolder = new File(oldFolderAbsolutePath);
        File newFolder = new File(newFolderAbsolutePath);

        if (!oldFolder.exists() || !oldFolder.isDirectory()) {
            throw new RuntimeException("Folder does not exist on disk");
        }

        // 3. Rename the folder on disk
        if (!oldFolder.renameTo(newFolder)) {
            throw new RuntimeException("Failed to rename folder on disk");
        }

        // 4. Update database paths
        for (FileUser file : filesToUpdate) {
            String relativePath = file.getPath().substring(currentPath.length()); // /sub1/file.png
            String updatedPath = newPath + relativePath;
            file.setPath(updatedPath);
            file.setName(newName);
            file.setUpdatedAt(new Date());
            fileUserRepository.save(file);
        }

        // 5. Return one FileNode (e.g., the root one)
        FileNode node = new FileNode();
        node.setName(newName);
        node.setPath(newPath);
        node.setDirectory(true);

        return ResponseEntity.ok(node);
    }

    @Override
    public Page<FileNode> getStarredFiles(Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<FileUser> starredFiles = fileUserRepository.getStarredByUserId(userId, pageable);
        return starredFiles.map(fileUserMapper::fromFileUserToFileNode);
    }

    @Override
    public String setStarred(Long id) {
        FileUser file = fileUserRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        file.setIsStarred(!file.getIsStarred());
        fileUserRepository.save(file);
        return "File starred status updated successfully";
    }

    @Override
    public Page<FileNode> getDeletedFileTree(Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<FileUser> _deletedFileUsers = fileUserRepository
                .findByUserIdAndDeletedAtIsNotNullAndIsDirectoryFalse(userId, pageable);

        return _deletedFileUsers.map(fileUserMapper::fromFileUserToFileNode);
    }

    @Override
    public String SoftdeleteFolderById(Long userId, String path) {

        List<FileUser> allSubItems = fileUserRepository.findByPathStartingWithAndUserIdAndDeletedAtIsNull(path,
                userId);
        allSubItems.forEach(item -> item.setDeletedAt(new Date()));
        fileUserRepository.saveAll(allSubItems);

        return "Folder soft deleted successfully";
    }

}
