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
public class ExportOrdersResponse {
    private int status;

    @JsonProperty("is_background_downloading")
    private int isBackgroundDownloading;

    @JsonProperty("download_url")
    private String downloadUrl;
}
