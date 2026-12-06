package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemRequest {
    private String name;
    private String sku;
    private Object units;

    @JsonProperty("selling_price")
    private Object sellingPrice;

    private Object discount;
    private Object tax;
    private Object hsn;
    private String brand;
    private String color;
    private String size;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("qc_enable")
    private Object qcEnable;

    @JsonProperty("qc_product_name")
    private String qcProductName;

    @JsonProperty("qc_product_image")
    private String qcProductImage;

    @JsonProperty("qc_brand")
    private String qcBrand;

    @JsonProperty("qc_color")
    private String qcColor;

    @JsonProperty("qc_size")
    private String qcSize;

    @JsonProperty("qc_serial_no")
    private String qcSerialNo;

    @JsonProperty("qc_used_check")
    private String qcUsedCheck;

    @JsonProperty("qc_sealtag_check")
    private String qcSealtagCheck;

    @JsonProperty("qc_brand_box")
    private String qcBrandBox;

    @JsonProperty("qc_check_damaged_product")
    private String qcCheckDamagedProduct;

    @JsonProperty("exchange_item_id")
    private String exchangeItemId;

    @JsonProperty("exchange_item_name")
    private String exchangeItemName;

    @JsonProperty("exchange_item_sku")
    private String exchangeItemSku;
}
