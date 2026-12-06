package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MapOrderProductsRequest {
    private List<MapItem> data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MapItem {
        @JsonProperty("order_id")
        private Object orderId;

        @JsonProperty("order_product_id")
        private Object orderProductId;

        @JsonProperty("master_sku")
        private String masterSku;
    }
}
