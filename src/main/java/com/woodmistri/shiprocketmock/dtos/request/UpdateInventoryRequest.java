package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateInventoryRequest {
    private Object quantity;
    private String action;
}
