package com.example.demo.dto;

import lombok.Data;

@Data
public class FileShareDTO {
    private Long targetUserId;
    private String permissionType;
}
