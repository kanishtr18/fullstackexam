package com.example.demo.service;

import com.example.demo.dto.FileShareDTO;
import com.example.demo.dto.FileUploadDTO;
import com.example.demo.dto.VersionCreateDTO;
import com.example.demo.entity.File;
import com.example.demo.entity.Fileversion;
import com.example.demo.entity.Folder;
import com.example.demo.entity.Permission;
import com.example.demo.entity.User;
import com.example.demo.repository.FileRepository;
import com.example.demo.repository.FileversionRepository;
import com.example.demo.repository.FolderRepository;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@Service
public class FileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileRepository fileRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private FileversionRepository fileVersionRepository;

    public File uploadFile(FileUploadDTO request) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Owner not found"));

        long newUsed = owner.getUsedStorageBytes() + request.getSizeBytes();
        if (newUsed > owner.getTotalStorageBytes()) {
            throw new ResponseStatusException(PAYLOAD_TOO_LARGE, "User storage quota exceeded");
        }

        File file = new File();
        file.setFilename(request.getFilename());
        file.setSizeBytes(request.getSizeBytes());
        file.setUploadedAt(LocalDateTime.now());
        file.setUpdatedAt(LocalDateTime.now());
        file.setCurrentVersion(1);
        file.setShared(false);
        file.setSharedCount(0);
        file.setOwner(owner);

        if (request.getFolderId() != null) {
            Folder folder = folderRepository.findById(request.getFolderId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Folder not found"));
            file.setFolder(folder);
        }

        owner.setUsedStorageBytes(newUsed);
        userRepository.save(owner);
        File saved = fileRepository.save(file);

        Fileversion version = new Fileversion();
        version.setFile(saved);
        version.setVersionNumber(1);
        version.setChangedAt(LocalDateTime.now());
        version.setChangedBy(owner.getEmail());
        version.setNote("Initial upload");
        fileVersionRepository.save(version);

        saved.getVersions().add(version);
        return saved;
    }

    public File getFileById(Long fileId) {
        return fileRepository.findById(fileId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "File not found"));
    }

    public File getFileForUser(Long fileId, Long userId) {
        File file = getFileById(fileId);
        if (file.getOwner().getId().equals(userId)) {
            return file;
        }

        boolean hasPermission = permissionRepository.findByFileFileIdAndUserId(fileId, userId).isPresent();
        if (!hasPermission) {
            throw new ResponseStatusException(FORBIDDEN, "User is not authorized to access this file");
        }
        return file;
    }

    @Transactional
    public File shareFile(Long fileId, FileShareDTO request) {
        File file = getFileById(fileId);
        User targetUser = userRepository.findById(request.getTargetUserId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Target user not found"));

        Optional<Permission> existing = permissionRepository.findByFileFileIdAndUserId(fileId, targetUser.getId());
        Permission permission = existing.orElseGet(Permission::new);
        permission.setFile(file);
        permission.setUser(targetUser);
        permission.setType(request.getPermissionType() == null ? "VIEW" : request.getPermissionType().toUpperCase());
        Permission savedPermission = permissionRepository.save(permission);

        if (existing.isEmpty()) {
            file.getPermissions().add(savedPermission);
        }

        int permissionCount = file.getPermissions().size();
        file.setShared(permissionCount > 0);
        file.setSharedCount(permissionCount);
        return fileRepository.save(file);
    }

    @Transactional
    public Fileversion addFileVersion(Long fileId, VersionCreateDTO request) {
        File file = getFileById(fileId);
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        if (!file.getOwner().getId().equals(user.getId()) && permissionRepository.findByFileFileIdAndUserId(fileId, request.getUserId()).isEmpty()) {
            throw new ResponseStatusException(FORBIDDEN, "User cannot add a version to this file");
        }

        long sizeDelta = request.getSizeBytes() - file.getSizeBytes();
        if (sizeDelta > 0 && file.getOwner().getUsedStorageBytes() + sizeDelta > file.getOwner().getTotalStorageBytes()) {
            throw new ResponseStatusException(PAYLOAD_TOO_LARGE, "Storage quota exceeded after version update");
        }

        file.getOwner().setUsedStorageBytes(file.getOwner().getUsedStorageBytes() + sizeDelta);
        file.setSizeBytes(request.getSizeBytes());
        file.setUpdatedAt(LocalDateTime.now());
        file.setCurrentVersion(file.getCurrentVersion() + 1);

        Fileversion version = new Fileversion();
        version.setFile(file);
        version.setVersionNumber(file.getCurrentVersion());
        version.setChangedAt(LocalDateTime.now());
        version.setChangedBy(user.getEmail());
        version.setNote(request.getNote() != null ? request.getNote() : "Version update");
        fileVersionRepository.save(version);

        userRepository.save(file.getOwner());
        File updated = fileRepository.save(file);
        updated.getVersions().add(version);
        return version;
    }

    public List<File> listFilesByOwner(Long ownerId) {
        userRepository.findById(ownerId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
        return fileRepository.findByOwnerId(ownerId);
    }

    public List<File> listSharedFilesForUser(Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
        return fileRepository.findSharedWithUser(userId);
    }

    public List<Fileversion> listVersions(Long fileId) {
        fileRepository.findById(fileId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "File not found"));
        return fileVersionRepository.findByFileFileIdOrderByVersionNumberDesc(fileId);
    }

    public File getMostSharedFile() {
        return fileRepository.findTopSharedFiles(PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No shared files found"));
    }
}
