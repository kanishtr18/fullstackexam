package com.example.demo.controller;

import com.example.demo.entity.File;
import com.example.demo.entity.User;
import com.example.demo.service.FileService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private UserService userService;

    @Autowired
    private FileService fileService;

    @GetMapping("/max-storage")
    public User getUserWithMaxStorage() {
        return userService.findMaxStorageUser();
    }

    @GetMapping("/most-shared")
    public File getMostSharedFile() {
        return fileService.getMostSharedFile();
    }
}
