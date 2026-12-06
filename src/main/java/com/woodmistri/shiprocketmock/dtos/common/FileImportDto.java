package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileImportDto {
    private Long id;
    private Long companyId;
    private String importType;
    private String fileName;
    private String status = "1";
    private int statusCode = 200;
    private String message;
    private int recordsTotal;
    private int recordsProcessed;
    private int recordsFailed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
