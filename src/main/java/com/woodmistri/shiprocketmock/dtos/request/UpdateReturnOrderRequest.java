package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateReturnOrderRequest {
    @JsonProperty("order_id")
    private Object orderId;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> action;
    private Object length;
    private Object breadth;
    private Object height;
    private Object weight;

    @JsonProperty("return_warehouse_id")
    private Object returnWarehouseId;

    @JsonProperty("pickup_location")
    private String pickupLocation;
}
