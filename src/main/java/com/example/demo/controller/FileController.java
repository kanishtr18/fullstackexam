package com.example.demo.controller;

import com.example.demo.dto.FileShareDTO;
import com.example.demo.dto.FileUploadDTO;
import com.example.demo.dto.VersionCreateDTO;
import com.example.demo.entity.File;
import com.example.demo.entity.Fileversion;
import com.example.demo.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/files")
    @ResponseStatus(HttpStatus.CREATED)
    public File uploadFile(@RequestBody FileUploadDTO request) {
        return fileService.uploadFile(request);
    }

    @GetMapping("/files/{fileId}")
    public File getFile(@PathVariable Long fileId, @RequestParam Long userId) {
        return fileService.getFileForUser(fileId, userId);
    }

    @PostMapping("/files/{fileId}/share")
    public File shareFile(@PathVariable Long fileId, @RequestBody FileShareDTO request) {
        return fileService.shareFile(fileId, request);
    }

    @PostMapping("/files/{fileId}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    public Fileversion addVersion(@PathVariable Long fileId, @RequestBody VersionCreateDTO request) {
        return fileService.addFileVersion(fileId, request);
    }

    @GetMapping("/users/{userId}/files")
    public List<File> listOwnerFiles(@PathVariable Long userId) {
        return fileService.listFilesByOwner(userId);
    }

    @GetMapping("/users/{userId}/shared-files")
    public List<File> listSharedFiles(@PathVariable Long userId) {
        return fileService.listSharedFilesForUser(userId);
    }

    @GetMapping("/files/{fileId}/versions")
    public List<Fileversion> listFileVersions(@PathVariable Long fileId) {
        return fileService.listVersions(fileId);
    }
}
