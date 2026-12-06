package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodmistri.shiprocketmock.dtos.common.PaginationMeta;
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
public class InternationalTrackingResponse {
    private List<InternationalTrackItem> data;
    private Meta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Meta {
        private Map<String, Object> counts;
        private PaginationMeta pagination;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternationalTrackItem {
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

        @JsonProperty("customer_latitude")
        private String customerLatitude;

        @JsonProperty("customer_longitude")
        private String customerLongitude;

        @JsonProperty("customer_alternate_phone")
        private String customerAlternatePhone;

        @JsonProperty("pickup_location")
        private String pickupLocation;

        @JsonProperty("package_instructions")
        private String packageInstructions;

        @JsonProperty("order_type")
        private int orderType;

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

        @JsonProperty("awd_etds")
        private Object awdEtds;

        @JsonProperty("master_status")
        private String masterStatus;

        @JsonProperty("payment_method")
        private String paymentMethod;

        @JsonProperty("change_payment_mode")
        private boolean changePaymentMode;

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

        @JsonProperty("pickup_boy_name")
        private String pickupBoyName;

        @JsonProperty("pickup_boy_contact_no")
        private String pickupBoyContactNo;

        private List<OrderListResponse.OrderProductSummary> products;
        private List<InternationalShipmentItem> shipments;
        private int cod;
        private List<String> activities;

        @JsonProperty("allow_return")
        private int allowReturn;

        @JsonProperty("is_incomplete")
        private int isIncomplete;

        private List<Object> errors;

        @JsonProperty("pickup_exception_reason")
        private String pickupExceptionReason;

        @JsonProperty("rto_prediction")
        private String rtoPrediction;

        @JsonProperty("show_escalation_btn")
        private int showEscalationBtn;

        @JsonProperty("escalation_status")
        private String escalationStatus;

        @JsonProperty("pii_removed")
        private int piiRemoved;

        @JsonProperty("allow_multiship")
        private boolean allowMultiship;

        private Map<String, Object> others;

        @JsonProperty("package_list")
        private Map<String, Object> packageList;

        @JsonProperty("pickup_address_detail")
        private Map<String, Object> pickupAddressDetail;

        @JsonProperty("rto_address")
        private List<Object> rtoAddress;

        @JsonProperty("re_escalate")
        private int reEscalate;

        @JsonProperty("seller_request")
        private Map<String, Object> sellerRequest;

        private String engage;

        @JsonProperty("total_dead_weight")
        private Object totalDeadWeight;

        @JsonProperty("total_volumetric_weight")
        private Object totalVolumetricWeight;

        @JsonProperty("total_order_value")
        private Object totalOrderValue;

        private Object boxes;

        @JsonProperty("order_tag")
        private List<Object> orderTag;

        @JsonProperty("is_return")
        private int isReturn;

        @JsonProperty("is_b2b")
        private boolean isB2b;

        @JsonProperty("is_insurance_opt")
        private boolean isInsuranceOpt;

        @JsonProperty("manifest_id")
        private String manifestId;

        @JsonProperty("manifest_generated")
        private boolean manifestGenerated;

        @JsonProperty("awb_data")
        private Map<String, Object> awbData;

        @JsonProperty("escalation_history")
        private List<Object> escalationHistory;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternationalShipmentItem {
        private Long id;

        @JsonProperty("isd_code")
        private String isdCode;

        private String courier;

        @JsonProperty("courier_id")
        private Long courierId;

        @JsonProperty("shipping_charges")
        private String shippingCharges;

        private String weight;
        private String dimensions;

        @JsonProperty("shipped_date")
        private String shippedDate;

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

        @JsonProperty("saral_etd")
        private String saralEtd;

        @JsonProperty("rto_delivered_date")
        private String rtoDeliveredDate;

        @JsonProperty("delivered_date")
        private String deliveredDate;

        @JsonProperty("etd_escalation_btn")
        private boolean etdEscalationBtn;

        @JsonProperty("rto_initiated_date")
        private String rtoInitiatedDate;

        @JsonProperty("package_images")
        private String packageImages;

        @JsonProperty("weight_action")
        private Object weightAction;

        private int status;

        @JsonProperty("pickup_id")
        private String pickupId;

        @JsonProperty("delivery_executive_name")
        private String deliveryExecutiveName;

        @JsonProperty("delivery_executive_number")
        private String deliveryExecutiveNumber;
    }
}
