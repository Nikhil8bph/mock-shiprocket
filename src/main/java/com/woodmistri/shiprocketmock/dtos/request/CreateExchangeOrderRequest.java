package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateExchangeOrderRequest {
    @JsonProperty("order_items")
    private List<OrderItemRequest> orderItems;

    @JsonProperty("buyer_pickup_first_name")
    private String buyerPickupFirstName;

    @JsonProperty("buyer_pickup_last_name")
    private String buyerPickupLastName;

    @JsonProperty("buyer_pickup_email")
    private String buyerPickupEmail;

    @JsonProperty("buyer_pickup_address")
    private String buyerPickupAddress;

    @JsonProperty("buyer_pickup_address_2")
    private String buyerPickupAddress2;

    @JsonProperty("buyer_pickup_city")
    private String buyerPickupCity;

    @JsonProperty("buyer_pickup_state")
    private String buyerPickupState;

    @JsonProperty("buyer_pickup_country")
    private String buyerPickupCountry;

    @JsonProperty("buyer_pickup_phone")
    private Object buyerPickupPhone;

    @JsonProperty("buyer_pickup_pincode")
    private Object buyerPickupPincode;

    @JsonProperty("buyer_shipping_first_name")
    private String buyerShippingFirstName;

    @JsonProperty("buyer_shipping_last_name")
    private String buyerShippingLastName;

    @JsonProperty("buyer_shipping_email")
    private String buyerShippingEmail;

    @JsonProperty("buyer_shipping_address")
    private String buyerShippingAddress;

    @JsonProperty("buyer_shipping_address_2")
    private String buyerShippingAddress2;

    @JsonProperty("buyer_shipping_city")
    private String buyerShippingCity;

    @JsonProperty("buyer_shipping_state")
    private String buyerShippingState;

    @JsonProperty("buyer_shipping_country")
    private String buyerShippingCountry;

    @JsonProperty("buyer_shipping_phone")
    private Object buyerShippingPhone;

    @JsonProperty("buyer_shipping_pincode")
    private Object buyerShippingPincode;

    @JsonProperty("seller_pickup_location_id")
    private Object sellerPickupLocationId;

    @JsonProperty("seller_shipping_location_id")
    private Object sellerShippingLocationId;

    @JsonProperty("exchange_order_id")
    private String exchangeOrderId;

    @JsonProperty("return_order_id")
    private String returnOrderId;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("order_date")
    private String orderDate;

    @JsonProperty("channel_id")
    private Object channelId;

    @JsonProperty("existing_order_id")
    private Object existingOrderId;

    @JsonProperty("return_reason")
    private String returnReason;

    @JsonProperty("sub_total")
    private Object subTotal;

    @JsonProperty("shipping_charges")
    private Object shippingCharges;

    @JsonProperty("giftwrap_charges")
    private Object giftwrapCharges;

    @JsonProperty("total_discount")
    private Object totalDiscount;

    @JsonProperty("transaction_charges")
    private Object transactionCharges;

    @JsonProperty("exchange_length")
    private Object exchangeLength;

    @JsonProperty("exchange_breadth")
    private Object exchangeBreadth;

    @JsonProperty("exchange_height")
    private Object exchangeHeight;

    @JsonProperty("exchange_weight")
    private Object exchangeWeight;

    @JsonProperty("return_length")
    private Object returnLength;

    @JsonProperty("return_breadth")
    private Object returnBreadth;

    @JsonProperty("return_height")
    private Object returnHeight;

    @JsonProperty("return_weight")
    private Object returnWeight;

    @JsonProperty("qc_check")
    private Object qcCheck;
}
