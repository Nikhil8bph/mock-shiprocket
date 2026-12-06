package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternationalKycRequest {
    @JsonProperty("organization_type")
    private String organizationType;

    @JsonProperty("ip_address")
    private String ipAddress;

    private List<DocumentGroup> documents;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocumentGroup {
        private String name;
        private List<Object> attachment;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AttachmentItem {
        private String file;
    }
}
