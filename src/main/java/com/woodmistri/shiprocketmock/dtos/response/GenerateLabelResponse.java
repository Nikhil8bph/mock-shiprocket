package com.woodmistri.shiprocketmock.dtos.response;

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
public class GenerateLabelResponse {
    @JsonProperty("label_created")
    private int labelCreated;

    @JsonProperty("label_url")
    private String labelUrl;

    private String response;

    @JsonProperty("not_created")
    private List<Long> notCreated;
}
