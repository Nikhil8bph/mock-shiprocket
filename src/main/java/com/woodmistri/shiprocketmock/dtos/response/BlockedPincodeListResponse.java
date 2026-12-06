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
public class BlockedPincodeListResponse {
    private BlockedData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlockedData {
        @JsonProperty("delivery_blocked")
        private List<String> deliveryBlocked;

        private long total;

        @JsonProperty("per_page")
        private int perPage;

        @JsonProperty("current_page")
        private int currentPage;

        @JsonProperty("last_page")
        private int lastPage;
    }
}
