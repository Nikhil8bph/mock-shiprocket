package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddPickupLocationRequest {
    @JsonProperty("pickup_location")
    private String pickupLocation;

    private String name;
    private String email;
    private Object phone;
    private String address;

    @JsonProperty("address_2")
    private String address2;

    private String city;
    private String state;
    private String country;

    @JsonProperty("pin_code")
    private Object pinCode;

    private Object lat;

    @JsonProperty("long")
    private Object lng;

    private String gstin;

    @JsonProperty("alternate_phone")
    private Object alternatePhone;

    @JsonProperty("address_type")
    private String addressType;

    @JsonProperty("vendor_name")
    private String vendorName;
}
