package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodmistri.shiprocketmock.dtos.common.AssignedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentDetailResponse {
    private ShipmentDetail data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentDetail {
        private Long id;

        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("channel_id")
        private Long channelId;

        @JsonProperty("company_id")
        private Long companyId;

        @JsonProperty("invoice_no")
        private String invoiceNo;

        @JsonProperty("invoice_date")
        private String invoiceDate;

        private String courier;

        @JsonProperty("sr_courier_id")
        private Long srCourierId;

        private String awb;

        @JsonProperty("awb_assign_date")
        private String awbAssignDate;

        @JsonProperty("pickup_generated_date")
        private String pickupGeneratedDate;

        @JsonProperty("pickup_token_number")
        private String pickupTokenNumber;

        private String method;
        private String weight;
        private String dimensions;
        private int quantity;
        private String cost;
        private String tax;

        @JsonProperty("cod_charges")
        private String codCharges;

        private String total;

        @JsonProperty("shipping_address")
        private ShippingAddress shippingAddress;

        @JsonProperty("customer_details")
        private CustomerDetails customerDetails;

        private int status;

        @JsonProperty("shipped_date")
        private String shippedDate;

        @JsonProperty("delivered_date")
        private String deliveredDate;

        @JsonProperty("returned_date")
        private String returnedDate;

        @JsonProperty("label_url")
        private String labelUrl;

        @JsonProperty("manifest_url")
        private String manifestUrl;

        @JsonProperty("created_at")
        private AssignedDateTime createdAt;

        @JsonProperty("updated_at")
        private AssignedDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingAddress {
        private String city;
        private String state;
        private String address;
        private String country;
        private String pincode;

        @JsonProperty("address_2")
        private String address2;

        @JsonProperty("company_name")
        private String companyName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerDetails {
        private String name;
        private String email;
        private String phone;
    }
}
