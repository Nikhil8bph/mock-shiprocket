package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateReturnOrderRequest {
    @JsonProperty("order_id")
    private Object orderId;

    @JsonProperty("order_date")
    private String orderDate;

    @JsonProperty("channel_id")
    private Object channelId;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("pickup_customer_name")
    private String pickupCustomerName;

    @JsonProperty("pickup_last_name")
    private String pickupLastName;

    @JsonProperty("pickup_address")
    private String pickupAddress;

    @JsonProperty("pickup_address_2")
    private String pickupAddress2;

    @JsonProperty("pickup_city")
    private String pickupCity;

    @JsonProperty("pickup_state")
    private String pickupState;

    @JsonProperty("pickup_country")
    private String pickupCountry;

    @JsonProperty("pickup_pincode")
    private Object pickupPincode;

    @JsonProperty("pickup_email")
    private String pickupEmail;

    @JsonProperty("pickup_phone")
    private Object pickupPhone;

    @JsonProperty("pickup_isd_code")
    private String pickupIsdCode;

    @JsonProperty("shipping_customer_name")
    private String shippingCustomerName;

    @JsonProperty("shipping_last_name")
    private String shippingLastName;

    @JsonProperty("shipping_address")
    private String shippingAddress;

    @JsonProperty("shipping_address_2")
    private String shippingAddress2;

    @JsonProperty("shipping_city")
    private String shippingCity;

    @JsonProperty("shipping_country")
    private String shippingCountry;

    @JsonProperty("shipping_pincode")
    private Object shippingPincode;

    @JsonProperty("shipping_state")
    private String shippingState;

    @JsonProperty("shipping_email")
    private String shippingEmail;

    @JsonProperty("shipping_isd_code")
    private String shippingIsdCode;

    @JsonProperty("shipping_phone")
    private Object shippingPhone;

    @JsonProperty("order_items")
    private List<OrderItemRequest> orderItems;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("total_discount")
    private Object totalDiscount;

    @JsonProperty("sub_total")
    private Object subTotal;

    private Object length;
    private Object breadth;
    private Object height;
    private Object weight;

    @JsonProperty("request_pickup")
    private Object requestPickup;

    @JsonProperty("return_reason")
    private String returnReason;
}
