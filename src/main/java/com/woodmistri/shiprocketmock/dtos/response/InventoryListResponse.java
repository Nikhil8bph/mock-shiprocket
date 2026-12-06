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
public class InventoryListResponse {
    private List<InventoryItem> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryItem {
        private Long id;
        private String sku;

        @JsonProperty("category_name")
        private String categoryName;

        @JsonProperty("is_combo")
        private int isCombo;

        private String name;
        private String type;
        private String color;
        private String brand;

        @JsonProperty("total_quantity")
        private int totalQuantity;

        @JsonProperty("available_quantity")
        private int availableQuantity;

        @JsonProperty("blocked_quantity")
        private int blockedQuantity;

        @JsonProperty("updated_on")
        private String updatedOn;
    }
}
