package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QcProductUpdateRequest {
    private String sku;

    @JsonProperty("product_image")
    private String productImage;

    @JsonProperty("brand_box")
    private String brandBox;

    private String brand;
    private String color;
    private String size;

    @JsonProperty("serial_no")
    private String serialNo;

    @JsonProperty("product_imei")
    private String productImei;

    @JsonProperty("check_damaged_product")
    private Object checkDamagedProduct;
}
