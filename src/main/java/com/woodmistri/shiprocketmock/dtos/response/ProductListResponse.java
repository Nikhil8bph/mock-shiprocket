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
public class ProductListResponse {
    private List<ProductItem> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductItem {
        private Long id;
        private String sku;
        private String hsn;
        private String name;
        private String description;

        @JsonProperty("category_code")
        private String categoryCode;

        @JsonProperty("category_name")
        private String categoryName;

        @JsonProperty("category_tax_code")
        private String categoryTaxCode;

        private String image;
        private String weight;
        private String size;

        @JsonProperty("cost_price")
        private String costPrice;

        private String mrp;

        @JsonProperty("tax_code")
        private String taxCode;

        @JsonProperty("low_stock")
        private int lowStock;

        private String ean;
        private String upc;
        private String isbn;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("updated_at")
        private String updatedAt;

        private int quantity;
        private String color;
        private String brand;
        private String dimensions;
        private String status;
        private String type;
    }
}
