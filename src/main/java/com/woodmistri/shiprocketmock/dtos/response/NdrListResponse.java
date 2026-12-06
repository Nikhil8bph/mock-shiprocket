package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NdrListResponse {
    private List<NdrItem> data;
    private PaginationMeta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NdrItem {
        private Long id;

        @JsonProperty("shipment_id")
        private Long shipmentId;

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

        @JsonProperty("payment_status")
        private String paymentStatus;

        private String status;

        @JsonProperty("status_code")
        private int statusCode;

        @JsonProperty("payment_method")
        private String paymentMethod;

        @JsonProperty("created_at")
        private String createdAt;

        private String reason;
        private int attempts;

        @JsonProperty("ndr_raised_at")
        private String ndrRaisedAt;

        private String courier;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("escalation_status")
        private String escalationStatus;

        @JsonProperty("product_name")
        private String productName;

        @JsonProperty("product_price")
        private String productPrice;

        @JsonProperty("shipment_channel_id")
        private Long shipmentChannelId;

        private List<NdrHistoryItem> history;

        @JsonProperty("delivered_date")
        private String deliveredDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NdrHistoryItem {
        private Long id;

        @JsonProperty("ndr_id")
        private Long ndrId;

        @JsonProperty("ndr_reason")
        private String ndrReason;

        @JsonProperty("action_by")
        private int actionBy;

        @JsonProperty("ndr_attempt")
        private int ndrAttempt;

        private String medium;

        @JsonProperty("ndr_push_status")
        private int ndrPushStatus;

        private String comment;

        @JsonProperty("call_center_call_recording")
        private String callCenterCallRecording;

        @JsonProperty("call_center_recording_date")
        private String callCenterRecordingDate;

        @JsonProperty("proof_recording")
        private String proofRecording;

        @JsonProperty("proof_image")
        private String proofImage;

        @JsonProperty("sms_response")
        private String smsResponse;

        @JsonProperty("ndr_raised_at")
        private String ndrRaisedAt;
    }
}
