package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PickupLocationsListResponse {
    private PickupLocationsData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PickupLocationsData {
        @JsonProperty("shipping_address")
        private List<ShippingAddressItem> shippingAddress;

        @JsonProperty("allow_more")
        private String allowMore;

        @JsonProperty("is_blackbox_seller")
        private boolean isBlackboxSeller;

        @JsonProperty("company_name")
        private String companyName;

        @JsonProperty("recent_addresses")
        private List<Object> recentAddresses;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingAddressItem {
        private Long id;

        @JsonProperty("pickup_location")
        private String pickupLocation;

        @JsonProperty("pickup_code")
        private String pickupCode;

        @JsonProperty("address_type")
        private String addressType;

        private String address;

        @JsonProperty("address_2")
        private String address2;

        private String city;
        private String state;
        private String country;

        @JsonProperty("pin_code")
        private String pinCode;

        private String email;
        private String phone;
        private String name;

        @JsonProperty("company_id")
        private Long companyId;

        private String gstin;

        @JsonProperty("vendor_name")
        private String vendorName;

        private int status;

        @JsonProperty("phone_verified")
        private int phoneVerified;

        private String lat;

        @JsonProperty("long")
        private String lng;

        @JsonProperty("alternate_phone")
        private String alternatePhone;

        @JsonProperty("rto_address_id")
        private Long rtoAddressId;

        @JsonProperty("is_primary_location")
        private int isPrimaryLocation;
    }
}
