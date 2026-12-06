package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderCreateResponse {
    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("shipment_id")
    private Long shipmentId;

    private String status;

    @JsonProperty("status_code")
    private int statusCode;

    @JsonProperty("onboarding_completed_now")
    private Integer onboardingCompletedNow;

    @JsonProperty("awb_code")
    private String awbCode;

    @JsonProperty("courier_company_id")
    private Long courierCompanyId;

    @JsonProperty("courier_name")
    private String courierName;

    @JsonProperty("company_name")
    private String companyName;
}
