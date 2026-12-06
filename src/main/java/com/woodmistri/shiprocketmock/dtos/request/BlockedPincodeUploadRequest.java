package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BlockedPincodeUploadRequest {
    private PostcodePayload postcode;
    private String action;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PostcodePayload {
        @JsonProperty("delivery_blocked")
        private List<String> deliveryBlocked;
    }
}
