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
public class MapOrderProductItemResponse {
    private MapData data;

    @JsonProperty("status_code")
    private int statusCode;

    private boolean success;
    private String message;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MapData {
        @JsonProperty("order_id")
        private Object orderId;

        @JsonProperty("order_product_id")
        private Object orderProductId;

        @JsonProperty("master_sku")
        private String masterSku;
    }
}
