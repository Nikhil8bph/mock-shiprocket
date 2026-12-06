package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenerateManifestResponse {
    private Integer status;

    @JsonProperty("manifest_url")
    private String manifestUrl;

    private String message;

    @JsonProperty("check_ids")
    private List<Long> checkIds;
}
