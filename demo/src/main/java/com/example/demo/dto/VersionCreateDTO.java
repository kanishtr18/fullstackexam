package com.example.demo.dto;

import lombok.Data;

@Data
public class VersionCreateDTO {
    private Long userId;
    private String note;
    private long sizeBytes;
}
