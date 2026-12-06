package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssignAwbRequest {
    @JsonProperty("shipment_id")
    private Object shipmentId;

    @JsonProperty("courier_id")
    private Object courierId;

    private String status;

    @JsonProperty("is_return")
    private Object isReturn;
}
