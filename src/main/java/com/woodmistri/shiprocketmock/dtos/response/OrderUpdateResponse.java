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
public class OrderUpdateResponse {
    private boolean success;

    @JsonProperty("partially_update")
    private boolean partiallyUpdate;

    @JsonProperty("not_updated_fields")
    private String notUpdatedFields;

    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("shipment_id")
    private Long shipmentId;

    @JsonProperty("new_order_status")
    private String newOrderStatus;

    @JsonProperty("old_order_status")
    private int oldOrderStatus;

    @JsonProperty("awb_code")
    private String awbCode;

    @JsonProperty("courier_company_id")
    private String courierCompanyId;

    @JsonProperty("courier_name")
    private String courierName;
}
