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
public class ExchangeOrderResponse {
    private boolean success;
    private ExchangeData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExchangeData {
        @JsonProperty("forward_orders")
        private OrderLeg forwardOrders;

        @JsonProperty("return_orders")
        private OrderLeg returnOrders;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderLeg {
        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("channel_order_id")
        private String channelOrderId;

        @JsonProperty("shipment_id")
        private Long shipmentId;

        private String status;

        @JsonProperty("status_code")
        private int statusCode;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("courier_company_id")
        private String courierCompanyId;

        @JsonProperty("courier_name")
        private String courierName;
    }
}
