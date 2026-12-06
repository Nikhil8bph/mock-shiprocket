package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RaiseNdrSandboxRequest {
    @JsonProperty("awb_code")
    private String awbCode;

    private String reason;
    private String comments;
}
