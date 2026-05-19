package com.example.demo.controller;

import com.example.demo.dto.FolderRequestDTO;
import com.example.demo.entity.Folder;
import com.example.demo.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FolderController {

    @Autowired
    private FolderService folderService;

    @PostMapping("/folders")
    @ResponseStatus(HttpStatus.CREATED)
    public Folder createFolder(@RequestBody FolderRequestDTO request) {
        return folderService.createFolder(request);
    }

    @GetMapping("/users/{ownerId}/folders")
    public List<Folder> listUserFolders(@PathVariable Long ownerId) {
        return folderService.listFoldersForUser(ownerId);
    }

    
}
