package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodmistri.shiprocketmock.dtos.common.PaginationMeta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SandboxEmailLogResponse {
    private List<EmailItem> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailItem {
        private Long id;

        @JsonProperty("event_type")
        private String eventType;

        @JsonProperty("from_email")
        private String fromEmail;

        @JsonProperty("to_email")
        private String toEmail;

        private String subject;

        @JsonProperty("body_preview")
        private String bodyPreview;

        @JsonProperty("reference_id")
        private String referenceId;

        private String status;

        @JsonProperty("error_message")
        private String errorMessage;

        @JsonProperty("sent_at")
        private String sentAt;

        @JsonProperty("created_at")
        private String createdAt;
    }
}
