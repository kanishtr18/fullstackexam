package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StorageUsageDTO {
    private Long userId;
    private String email;
    private long totalStorageBytes;
    private long usedStorageBytes;
    private long availableBytes;
}
