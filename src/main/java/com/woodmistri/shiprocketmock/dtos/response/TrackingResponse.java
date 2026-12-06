package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingResponse {
    @JsonProperty("tracking_data")
    private TrackingData trackingData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TrackingData {
        @JsonProperty("track_status")
        private int trackStatus;

        @JsonProperty("shipment_status")
        private Integer shipmentStatus;

        @JsonProperty("shipment_track")
        private List<ShipmentTrackItem> shipmentTrack;

        @JsonProperty("shipment_track_activities")
        private List<ShipmentTrackActivityItem> shipmentTrackActivities;

        @JsonProperty("track_url")
        private String trackUrl;

        private String etd;
        private String error;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentTrackItem {
        private Long id;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("courier_company_id")
        private Long courierCompanyId;

        @JsonProperty("shipment_id")
        private Long shipmentId;

        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("pickup_date")
        private String pickupDate;

        @JsonProperty("delivered_date")
        private String deliveredDate;

        private String weight;
        private int packages;

        @JsonProperty("current_status")
        private String currentStatus;

        @JsonProperty("delivered_to")
        private String deliveredTo;

        private String destination;

        @JsonProperty("consignee_name")
        private String consigneeName;

        private String origin;

        @JsonProperty("courier_agent_details")
        private String courierAgentDetails;

        @JsonProperty("courier_name")
        private String courierName;

        private String edd;
        private String pod;

        @JsonProperty("pod_status")
        private String podStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentTrackActivityItem {
        private String date;
        private String status;
        private String activity;
        private String location;

        @JsonProperty("sr-status")
        private String srStatus;

        @JsonProperty("sr-status-label")
        private String srStatusLabel;
    }
}
