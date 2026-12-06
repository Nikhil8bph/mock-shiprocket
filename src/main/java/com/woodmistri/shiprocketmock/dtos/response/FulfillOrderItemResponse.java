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
public class FulfillOrderItemResponse {
    private FulfillData data;
    private boolean success;
    private String message;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FulfillData {
        @JsonProperty("order_id")
        private Object orderId;

        @JsonProperty("order_product_id")
        private Object orderProductId;

        private Object quantity;
        private String action;
    }
}
