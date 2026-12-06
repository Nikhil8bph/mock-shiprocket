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
public class CourierListResponse {
    @JsonProperty("total_courier_count")
    private int totalCourierCount;

    @JsonProperty("serviceable_pincodes_count")
    private int serviceablePincodesCount;

    @JsonProperty("pickup_pincodes_count")
    private int pickupPincodesCount;

    @JsonProperty("total_rto_count")
    private int totalRtoCount;

    @JsonProperty("total_oda_count")
    private int totalOdaCount;

    @JsonProperty("courier_count")
    private int courierCount;

    @JsonProperty("courier_data")
    private List<CourierItem> courierData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourierItem {
        @JsonProperty("is_own_key_courier")
        private int isOwnKeyCourier;

        @JsonProperty("ownkey_courier_id")
        private int ownkeyCourierId;

        private Long id;

        @JsonProperty("min_weight")
        private double minWeight;

        @JsonProperty("base_courier_id")
        private Long baseCourierId;

        private String name;

        @JsonProperty("use_sr_postcodes")
        private int useSrPostcodes;

        private int type;
        private int status;

        @JsonProperty("courier_type")
        private int courierType;

        @JsonProperty("master_company")
        private String masterCompany;

        @JsonProperty("service_type")
        private int serviceType;

        private int mode;

        private CourierImage image;

        @JsonProperty("realtime_tracking")
        private String realtimeTracking;

        @JsonProperty("delivery_boy_contact")
        private String deliveryBoyContact;

        @JsonProperty("pod_available")
        private String podAvailable;

        @JsonProperty("call_before_delivery")
        private String callBeforeDelivery;

        @JsonProperty("activated_date")
        private String activatedDate;

        @JsonProperty("newest_date")
        private String newestDate;

        @JsonProperty("shipment_count")
        private String shipmentCount;

        @JsonProperty("is_hyperlocal")
        private int isHyperlocal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourierImage {
        private String logo;

        @JsonProperty("small_logo")
        private String smallLogo;

        @JsonProperty("email_logo_s3_path")
        private String emailLogoS3Path;
    }
}
