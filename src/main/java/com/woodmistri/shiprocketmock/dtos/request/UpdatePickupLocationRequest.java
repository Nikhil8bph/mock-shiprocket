package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdatePickupLocationRequest {
    @JsonProperty("order_id")
    private Object orderId;

    @JsonProperty("pickup_location")
    private String pickupLocation;
}
