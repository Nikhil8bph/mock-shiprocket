package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PickupRequest {
    @JsonProperty("shipment_id")
    private Object shipmentId;

    @JsonProperty("pickup_date")
    private Object pickupDate;

    private String status;
}
