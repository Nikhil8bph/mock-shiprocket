package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
    private OrderDetail data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderDetail {
        private Long id;

        @JsonProperty("channel_id")
        private Long channelId;

        @JsonProperty("channel_name")
        private String channelName;

        @JsonProperty("base_channel_code")
        private String baseChannelCode;

        @JsonProperty("is_international")
        private int isInternational;

        @JsonProperty("is_document")
        private int isDocument;

        @JsonProperty("channel_order_id")
        private String channelOrderId;

        @JsonProperty("customer_name")
        private String customerName;

        @JsonProperty("customer_email")
        private String customerEmail;

        @JsonProperty("customer_phone")
        private String customerPhone;

        @JsonProperty("customer_address")
        private String customerAddress;

        @JsonProperty("customer_address_2")
        private String customerAddress2;

        @JsonProperty("customer_city")
        private String customerCity;

        @JsonProperty("customer_state")
        private String customerState;

        @JsonProperty("customer_pincode")
        private String customerPincode;

        @JsonProperty("customer_country")
        private String customerCountry;

        @JsonProperty("pickup_code")
        private String pickupCode;

        @JsonProperty("pickup_location")
        private String pickupLocation;

        @JsonProperty("pickup_location_id")
        private String pickupLocationId;

        private String currency;

        @JsonProperty("payment_status")
        private String paymentStatus;

        @JsonProperty("delivery_code")
        private String deliveryCode;

        private BigDecimal total;

        @JsonProperty("net_total")
        private String netTotal;

        @JsonProperty("other_charges")
        private String otherCharges;

        @JsonProperty("other_discounts")
        private String otherDiscounts;

        @JsonProperty("giftwrap_charges")
        private String giftwrapCharges;

        private int expedited;
        private String sla;
        private int cod;
        private BigDecimal tax;
        private BigDecimal discount;
        private String status;

        @JsonProperty("sub_status")
        private String subStatus;

        @JsonProperty("status_code")
        private int statusCode;

        @JsonProperty("master_status")
        private String masterStatus;

        @JsonProperty("payment_method")
        private String paymentMethod;

        @JsonProperty("purpose_of_shipment")
        private int purposeOfShipment;

        @JsonProperty("channel_created_at")
        private String channelCreatedAt;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("order_date")
        private String orderDate;

        @JsonProperty("updated_at")
        private String updatedAt;

        private List<OrderListResponse.OrderProductSummary> products;
        private OrderListResponse.OrderShipmentSummary shipments;
    }
}
