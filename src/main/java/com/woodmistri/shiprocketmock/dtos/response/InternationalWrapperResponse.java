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
public class InternationalWrapperResponse {
    @JsonProperty("pickup_location_added")
    private int pickupLocationAdded;

    @JsonProperty("order_created")
    private int orderCreated;

    @JsonProperty("awb_generated")
    private int awbGenerated;

    @JsonProperty("label_generated")
    private int labelGenerated;

    @JsonProperty("pickup_generated")
    private int pickupGenerated;

    @JsonProperty("manifest_generated")
    private int manifestGenerated;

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
    private String assignedDateTime;

    @JsonProperty("applied_weight")
    private double appliedWeight;

    private int cod;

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
