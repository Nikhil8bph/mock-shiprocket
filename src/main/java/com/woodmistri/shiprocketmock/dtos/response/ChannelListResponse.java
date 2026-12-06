package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelListResponse {
    private List<ChannelItem> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChannelItem {
        private Long id;
        private String name;
        private String status;

        @JsonProperty("connection_response")
        private String connectionResponse;

        @JsonProperty("channel_updated_at")
        private String channelUpdatedAt;

        @JsonProperty("status_code")
        private int statusCode;

        private Map<String, Object> settings;
        private List<Object> auth;
        private int connection;

        @JsonProperty("orders_sync")
        private int ordersSync;

        @JsonProperty("inventory_sync")
        private int inventorySync;

        @JsonProperty("catalog_sync")
        private int catalogSync;

        @JsonProperty("orders_synced_on")
        private String ordersSyncedOn;

        @JsonProperty("inventory_synced_on")
        private String inventorySyncedOn;

        @JsonProperty("base_channel_code")
        private String baseChannelCode;

        @JsonProperty("base_channel")
        private BaseChannel baseChannel;

        @JsonProperty("catalog_synced_on")
        private String catalogSyncedOn;

        @JsonProperty("brand_name")
        private String brandName;

        @JsonProperty("order_status_mapper")
        private String orderStatusMapper;

        @JsonProperty("payment_status_mapper")
        private String paymentStatusMapper;

        @JsonProperty("brand_logo")
        private String brandLogo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BaseChannel {
        private int id;
        private String name;
        private String code;
        private String type;
        private String logo;
        private String description;
    }
}
