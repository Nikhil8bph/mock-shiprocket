package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateProductRequest {
    private String name;
    private String sku;

    @JsonProperty("category_code")
    private String categoryCode;

    @JsonProperty("category_name")
    private String categoryName;

    private String type;
    private Object qty;

    @JsonAlias("HSN")
    private String hsn;

    private String description;
    private Object weight;
    private Object length;
    private Object width;
    private Object height;
    private String size;

    @JsonProperty("cost_price")
    private Object costPrice;

    private Object mrp;

    @JsonProperty("tax_code")
    private String taxCode;

    @JsonProperty("low_stock")
    private Object lowStock;

    private String ean;
    private String upc;
    private String isbn;
    private String color;
    private String brand;

    @JsonProperty("imei_serialnumber")
    private String imeiSerialnumber;

    private Object status;

    @JsonProperty("image_url")
    private String imageUrl;

    @JsonProperty("qc_details")
    private QcDetailsRequest qcDetails;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QcDetailsRequest {
        @JsonProperty("product_image")
        private String productImage;

        private String brand;
        private String color;
        private String size;

        @JsonProperty("product_imei")
        private String productImei;

        @JsonProperty("serial_no")
        private String serialNo;

        @JsonProperty("ean_barcode")
        private String eanBarcode;

        @JsonProperty("brand_tag")
        private Object brandTag;

        @JsonProperty("check_damaged_product")
        private Object checkDamagedProduct;
    }
}
