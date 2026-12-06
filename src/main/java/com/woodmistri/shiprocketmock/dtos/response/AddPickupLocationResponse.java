package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddPickupLocationResponse {
    private boolean success;
    private CreatedAddress address;

    @JsonProperty("pickup_id")
    private Long pickupId;

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("full_name")
    private String fullName;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreatedAddress {
        @JsonProperty("company_id")
        private Long companyId;

        @JsonProperty("pickup_code")
        private String pickupCode;

        @JsonProperty("pickup_location")
        private String pickupLocation;

        private String address;

        @JsonProperty("address_2")
        private String address2;

        @JsonProperty("address_type")
        private String addressType;

        private String city;
        private String state;
        private String country;
        private String gstin;

        @JsonProperty("pin_code")
        private String pinCode;

        private String phone;
        private String email;
        private String name;

        @JsonProperty("alternate_phone")
        private String alternatePhone;

        private String lat;

        @JsonProperty("long")
        private String lng;

        private int status;

        @JsonProperty("phone_verified")
        private int phoneVerified;

        @JsonProperty("rto_address_id")
        private Long rtoAddressId;

        @JsonProperty("extra_info")
        private String extraInfo;

        @JsonProperty("updated_at")
        private String updatedAt;

        @JsonProperty("created_at")
        private String createdAt;

        private Long id;
    }
}
