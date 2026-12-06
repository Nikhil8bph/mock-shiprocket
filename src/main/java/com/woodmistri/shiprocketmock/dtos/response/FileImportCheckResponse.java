package com.woodmistri.shiprocketmock.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileImportCheckResponse {
    private FileImportData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileImportData {
        private String status;
        private String message;
    }
}
