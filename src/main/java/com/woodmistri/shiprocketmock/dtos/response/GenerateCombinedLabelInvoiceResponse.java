package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateCombinedLabelInvoiceResponse {
    private boolean completed;

    @JsonProperty("file_url")
    private String fileUrl;

    @JsonProperty("error_file_url")
    private String errorFileUrl;

    @JsonProperty("success_count")
    private int successCount;

    @JsonProperty("error_count")
    private int errorCount;
}
