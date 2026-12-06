package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceabilityResponse {
    @JsonProperty("company_auto_shipment_insurance_setting")
    private Boolean companyAutoShipmentInsuranceSetting;

    @JsonProperty("covid_zones")
    private Map<String, Object> covidZones;

    private String currency;
    private Integer status;
    private ServiceabilityData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ServiceabilityData {
        @JsonProperty("is_recommendation_enabled")
        private Integer isRecommendationEnabled;

        @JsonProperty("recommended_by")
        private Map<String, Object> recommendedBy;

        @JsonProperty("recommended_courier_company_id")
        private Long recommendedCourierCompanyId;

        @JsonProperty("shiprocket_recommended_courier_id")
        private Long shiprocketRecommendedCourierId;

        @JsonProperty("available_courier_companies")
        private List<AvailableCourierCompany> availableCourierCompanies;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AvailableCourierCompany {
        private Long id;

        @JsonProperty("courier_company_id")
        private Long courierCompanyId;

        @JsonProperty("courier_name")
        private String courierName;

        @JsonProperty("base_courier_id")
        private Long baseCourierId;

        private int blocked;

        @JsonProperty("call_before_delivery")
        private String callBeforeDelivery;

        @JsonProperty("charge_weight")
        private double chargeWeight;

        private String city;
        private int cod;

        @JsonProperty("cod_charges")
        private BigDecimal codCharges;

        @JsonProperty("cod_multiplier")
        private double codMultiplier;

        @JsonProperty("courier_type")
        private String courierType;

        @JsonProperty("delivery_boy_contact")
        private String deliveryBoyContact;

        @JsonProperty("delivery_performance")
        private double deliveryPerformance;

        private String description;

        @JsonProperty("estimated_delivery_days")
        private String estimatedDeliveryDays;

        private String etd;

        @JsonProperty("etd_hours")
        private int etdHours;

        @JsonProperty("freight_charge")
        private BigDecimal freightCharge;

        @JsonProperty("is_hyperlocal")
        private boolean isHyperlocal;

        @JsonProperty("is_international")
        private int isInternational;

        @JsonProperty("is_surface")
        private boolean isSurface;

        @JsonProperty("min_weight")
        private double minWeight;

        private int mode;

        @JsonProperty("pickup_availability")
        private String pickupAvailability;

        @JsonProperty("pickup_performance")
        private double pickupPerformance;

        @JsonProperty("pod_available")
        private String podAvailable;

        @JsonProperty("realtime_tracking")
        private String realtimeTracking;

        private double rating;

        @JsonProperty("rto_charges")
        private BigDecimal rtoCharges;

        private BigDecimal rate;

        @JsonProperty("rate_details")
        private Map<String, Object> rateDetails;
    }
}
