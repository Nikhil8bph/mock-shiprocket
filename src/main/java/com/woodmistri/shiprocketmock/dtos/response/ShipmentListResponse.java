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
public class ShipmentListResponse {
    private List<ShipmentSummary> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentSummary {
        private String number;
        private String code;
        private Long id;

        @JsonProperty("order_id")
        private Long orderId;

        private List<ShipmentProduct> products;
        private String awb;
        private String status;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("channel_id")
        private Long channelId;

        @JsonProperty("channel_name")
        private String channelName;

        @JsonProperty("base_channel_code")
        private String baseChannelCode;

        @JsonProperty("payment_method")
        private String paymentMethod;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentProduct {
        private String name;
        private String sku;
        private int quantity;
    }
}
