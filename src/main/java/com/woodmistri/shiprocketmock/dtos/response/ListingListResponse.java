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
public class ListingListResponse {
    private List<ListingItem> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ListingItem {
        private Long id;
        private String title;
        private String image;
        private String price;
        private int quantity;
        private String sku;

        @JsonProperty("channel_sku")
        private String channelSku;

        @JsonProperty("channel_id")
        private Long channelId;

        @JsonProperty("channel_name")
        private String channelName;

        @JsonProperty("base_channel_code")
        private String baseChannelCode;

        @JsonProperty("channel_product_id")
        private String channelProductId;

        private int inventory;

        @JsonProperty("synced_on")
        private String syncedOn;

        private ListingProduct product;

        @JsonProperty("category_name")
        private String categoryName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ListingProduct {
        private Dimensions dimensions;
        private String weight;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Dimensions {
        private String length;
        private String width;
        private String height;
    }
}
