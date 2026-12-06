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
public class OrderListResponse {
    private List<OrderSummary> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderSummary {
        private Long id;

        @JsonProperty("channel_id")
        private Long channelId;

        @JsonProperty("channel_name")
        private String channelName;

        @JsonProperty("base_channel_code")
        private String baseChannelCode;

        @JsonProperty("channel_order_id")
        private String channelOrderId;

        @JsonProperty("customer_name")
        private String customerName;

        @JsonProperty("customer_email")
        private String customerEmail;

        @JsonProperty("customer_phone")
        private String customerPhone;

        @JsonProperty("customer_pincode")
        private String customerPincode;

        @JsonProperty("pickup_code")
        private String pickupCode;

        @JsonProperty("pickup_location")
        private String pickupLocation;

        @JsonProperty("payment_status")
        private String paymentStatus;

        private String total;
        private String tax;
        private String sla;

        @JsonProperty("shipping_method")
        private String shippingMethod;

        private int expedited;
        private String status;

        @JsonProperty("status_code")
        private int statusCode;

        @JsonProperty("payment_method")
        private String paymentMethod;

        @JsonProperty("is_international")
        private int isInternational;

        @JsonProperty("purpose_of_shipment")
        private int purposeOfShipment;

        @JsonProperty("channel_created_at")
        private String channelCreatedAt;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("updated_at")
        private String updatedAt;

        private List<OrderProductSummary> products;
        private List<OrderShipmentSummary> shipments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderProductSummary {
        private Long id;

        @JsonProperty("channel_order_product_id")
        private String channelOrderProductId;

        private String name;

        @JsonProperty("channel_sku")
        private String channelSku;

        private String sku;
        private int quantity;

        @JsonProperty("product_id")
        private Long productId;

        private int available;
        private String status;
        private String hsn;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderShipmentSummary {
        private Long id;

        @JsonProperty("isd_code")
        private String isdCode;

        private String courier;

        @JsonProperty("sr_courier_id")
        private Long srCourierId;

        private double weight;
        private double length;
        private double breadth;
        private double height;
        private String dimensions;

        @JsonProperty("pickup_scheduled_date")
        private String pickupScheduledDate;

        @JsonProperty("pickup_token_number")
        private String pickupTokenNumber;

        private String awb;

        @JsonProperty("return_awb")
        private String returnAwb;

        @JsonProperty("volumetric_weight")
        private double volumetricWeight;

        private String pod;
        private String etd;

        @JsonProperty("rto_delivered_date")
        private String rtoDeliveredDate;

        @JsonProperty("delivered_date")
        private String deliveredDate;

        @JsonProperty("etd_escalation_btn")
        private boolean etdEscalationBtn;
    }
}
