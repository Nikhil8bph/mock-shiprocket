package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateOrderRequest {
    @JsonProperty("order_id")
    private Object orderId;

    @JsonProperty("order_date")
    private String orderDate;

    @JsonProperty("pickup_location")
    private String pickupLocation;

    @JsonProperty("pickup_location_id")
    private Object pickupLocationId;

    @JsonProperty("channel_id")
    private Object channelId;

    private String comment;

    @JsonProperty("reseller_name")
    private String resellerName;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("billing_customer_name")
    private String billingCustomerName;

    @JsonProperty("billing_last_name")
    private String billingLastName;

    @JsonProperty("billing_address")
    private String billingAddress;

    @JsonProperty("billing_address_2")
    private String billingAddress2;

    @JsonProperty("billing_isd_code")
    private String billingIsdCode;

    @JsonProperty("billing_city")
    private String billingCity;

    @JsonProperty("billing_pincode")
    private Object billingPincode;

    @JsonProperty("billing_state")
    private String billingState;

    @JsonProperty("billing_country")
    private String billingCountry;

    @JsonProperty("billing_email")
    private String billingEmail;

    @JsonProperty("billing_phone")
    private Object billingPhone;

    @JsonProperty("billing_alternate_phone")
    private Object billingAlternatePhone;

    @JsonProperty("shipping_is_billing")
    private Object shippingIsBilling;

    @JsonProperty("shipping_customer_name")
    private String shippingCustomerName;

    @JsonProperty("shipping_last_name")
    private String shippingLastName;

    @JsonProperty("shipping_address")
    private String shippingAddress;

    @JsonProperty("shipping_address_2")
    private String shippingAddress2;

    @JsonProperty("isd_code")
    private String isdCode;

    @JsonProperty("shipping_city")
    private String shippingCity;

    @JsonProperty("shipping_pincode")
    private Object shippingPincode;

    @JsonProperty("shipping_country")
    private String shippingCountry;

    @JsonProperty("shipping_state")
    private String shippingState;

    @JsonProperty("shipping_email")
    private String shippingEmail;

    @JsonProperty("shipping_phone")
    private Object shippingPhone;

    @JsonProperty("order_items")
    private List<OrderItemRequest> orderItems;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("shipping_charges")
    private Object shippingCharges;

    @JsonProperty("giftwrap_charges")
    private Object giftwrapCharges;

    @JsonProperty("transaction_charges")
    private Object transactionCharges;

    @JsonProperty("total_discount")
    private Object totalDiscount;

    @JsonProperty("sub_total")
    private Object subTotal;

    private Object length;
    private Object breadth;
    private Object height;
    private Object weight;

    @JsonProperty("ewaybill_no")
    private String ewaybillNo;

    @JsonProperty("customer_gstin")
    private String customerGstin;

    @JsonProperty("invoice_number")
    private String invoiceNumber;

    @JsonProperty("order_type")
    private Object orderType;

    @JsonProperty("is_document")
    private Object isDocument;

    private String currency;

    // Wrapper-specific fields
    private String mode;

    @JsonProperty("request_pickup")
    private Object requestPickup;

    @JsonProperty("print_label")
    private Object printLabel;

    @JsonProperty("generate_manifest")
    private Object generateManifest;

    @JsonProperty("courier_id")
    private Object courierId;

    private String longitude;
    private String latitude;

    @JsonProperty("what3words_address")
    private String what3wordsAddress;

    @JsonProperty("checkout_shipping_method")
    private String checkoutShippingMethod;

    @JsonProperty("is_insurance_opt")
    private Object isInsuranceOpt;

    @JsonProperty("order_tag")
    private String orderTag;

    @JsonProperty("shipping_method")
    private String shippingMethod;

    @JsonProperty("purpose_of_shipment")
    private Object purposeOfShipment;

    private Object reasonOfExport;
    private Object commodity;
    private Object mies;
    private String igstPaymentStatus;

    @JsonProperty("Terms_Of_Invoice")
    private String termsOfInvoice;

    @JsonProperty("igst_amount")
    private Object igstAmount;

    private String ioss;
    private String eori;

    @JsonProperty("product_category")
    private String productCategory;

    @JsonProperty("vendor_details")
    private VendorDetailsRequest vendorDetails;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VendorDetailsRequest {
        private String email;
        private Object phone;
        private String name;
        private String address;

        @JsonProperty("address_2")
        private String address2;

        private String city;
        private String state;
        private String country;

        @JsonProperty("pin_code")
        private Object pinCode;

        @JsonProperty("pickup_location")
        private String pickupLocation;
    }
}
