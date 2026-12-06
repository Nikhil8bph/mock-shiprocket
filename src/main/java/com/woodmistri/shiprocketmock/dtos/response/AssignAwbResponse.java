package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodmistri.shiprocketmock.dtos.common.AssignedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssignAwbResponse {
    @JsonProperty("awb_assign_status")
    private int awbAssignStatus;

    private ResponseWrapper response;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ResponseWrapper {
        private AwbData data;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AwbData {
        @JsonProperty("courier_company_id")
        private Long courierCompanyId;

        @JsonProperty("awb_code")
        private String awbCode;

        private Integer cod;

        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("shipment_id")
        private Long shipmentId;

        @JsonProperty("awb_code_status")
        private Integer awbCodeStatus;

        @JsonProperty("assigned_date_time")
        private AssignedDateTime assignedDateTime;

        @JsonProperty("applied_weight")
        private Double appliedWeight;

        @JsonProperty("company_id")
        private Long companyId;

        @JsonProperty("courier_name")
        private String courierName;

        @JsonProperty("child_courier_name")
        private String childCourierName;

        @JsonProperty("pickup_scheduled_date")
        private String pickupScheduledDate;

        @JsonProperty("routing_code")
        private String routingCode;

        @JsonProperty("rto_routing_code")
        private String rtoRoutingCode;

        @JsonProperty("invoice_no")
        private String invoiceNo;

        @JsonProperty("transporter_id")
        private String transporterId;

        @JsonProperty("transporter_name")
        private String transporterName;

        @JsonProperty("shipped_by")
        private ShippedBy shippedBy;

        @JsonProperty("awb_assign_error")
        private String awbAssignError;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippedBy {
        @JsonProperty("shipper_company_name")
        private String shipperCompanyName;

        @JsonProperty("shipper_address_1")
        private String shipperAddress1;

        @JsonProperty("shipper_address_2")
        private String shipperAddress2;

        @JsonProperty("shipper_city")
        private String shipperCity;

        @JsonProperty("shipper_state")
        private String shipperState;

        @JsonProperty("shipper_country")
        private String shipperCountry;

        @JsonProperty("shipper_postcode")
        private String shipperPostcode;

        @JsonProperty("shipper_first_mile_activated")
        private int shipperFirstMileActivated;

        @JsonProperty("shipper_phone")
        private String shipperPhone;

        private String lat;

        @JsonProperty("long")
        private String lng;

        @JsonProperty("shipper_email")
        private String shipperEmail;

        @JsonProperty("rto_company_name")
        private String rtoCompanyName;

        @JsonProperty("rto_address_1")
        private String rtoAddress1;

        @JsonProperty("rto_address_2")
        private String rtoAddress2;

        @JsonProperty("rto_city")
        private String rtoCity;

        @JsonProperty("rto_state")
        private String rtoState;

        @JsonProperty("rto_country")
        private String rtoCountry;

        @JsonProperty("rto_postcode")
        private String rtoPostcode;

        @JsonProperty("rto_phone")
        private String rtoPhone;

        @JsonProperty("rto_email")
        private String rtoEmail;
    }
}
