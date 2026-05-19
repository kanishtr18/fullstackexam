package com.example.demo.controller;

import com.example.demo.dto.StorageUsageDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{userId}/usage")
    public StorageUsageDTO getUsage(@PathVariable Long userId) {
        User user = userService.findById(userId);
        long available = user.getTotalStorageBytes() - user.getUsedStorageBytes();
        return new StorageUsageDTO(user.getId(), user.getEmail(), user.getTotalStorageBytes(), user.getUsedStorageBytes(), available);
    }
}
