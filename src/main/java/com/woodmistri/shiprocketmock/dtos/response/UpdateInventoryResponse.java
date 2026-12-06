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
public class UpdateInventoryResponse {
    private InventoryData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryData {
        @JsonProperty("available_quantity")
        private int availableQuantity;

        @JsonProperty("blocked_quantity")
        private int blockedQuantity;

        @JsonProperty("total_quantity")
        private int totalQuantity;
    }
}
