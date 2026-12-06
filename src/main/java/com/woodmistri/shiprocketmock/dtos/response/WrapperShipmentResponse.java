package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class WrapperShipmentResponse {
    private int status;
    private WrapperPayload payload;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WrapperPayload {
        @JsonProperty("pickup_location_added")
        private Integer pickupLocationAdded;

        @JsonProperty("order_created")
        private int orderCreated;

        @JsonProperty("awb_generated")
        private int awbGenerated;

        @JsonProperty("label_generated")
        private Integer labelGenerated;

        @JsonProperty("pickup_generated")
        private int pickupGenerated;

        @JsonProperty("manifest_generated")
        private Integer manifestGenerated;

        @JsonProperty("pickup_scheduled_date")
        private String pickupScheduledDate;

        @JsonProperty("pickup_booked_date")
        private String pickupBookedDate;

        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("shipment_id")
        private Long shipmentId;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("courier_company_id")
        private Long courierCompanyId;

        @JsonProperty("courier_name")
        private String courierName;

        @JsonProperty("assigned_date_time")
        private AssignedDateTime assignedDateTime;

        @JsonProperty("applied_weight")
        private double appliedWeight;

        private int cod;

        @JsonProperty("is_return")
        private Integer isReturn;

        @JsonProperty("label_url")
        private String labelUrl;

        @JsonProperty("manifest_url")
        private String manifestUrl;

        @JsonProperty("routing_code")
        private String routingCode;

        @JsonProperty("rto_routing_code")
        private String rtoRoutingCode;

        @JsonProperty("pickup_token_number")
        private String pickupTokenNumber;
    }
}
