package com.example.demo.dto;

import lombok.Data;

@Data
public class FileUploadDTO {
    private String filename;
    private long sizeBytes;
    private Long ownerId;
    private Long folderId;
}
