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
public class StatementListResponse {
    private List<StatementItem> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatementItem {
        @JsonProperty("transaction_id")
        private String transactionId;

        @JsonProperty("order_id")
        private String orderId;

        @JsonProperty("channel_order_id")
        private String channelOrderId;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("return_awb_code")
        private String returnAwbCode;

        @JsonProperty("applied_weight")
        private String appliedWeight;

        @JsonProperty("charged_weight")
        private String chargedWeight;

        @JsonProperty("billed_weight")
        private String billedWeight;

        private String action;
        private String charge;
        private String description;

        @JsonProperty("debit_amount")
        private String debitAmount;

        @JsonProperty("credit_amount")
        private String creditAmount;

        @JsonProperty("balance_amount")
        private String balanceAmount;

        @JsonProperty("balance_weight")
        private double balanceWeight;

        @JsonProperty("volumetric_weight")
        private String volumetricWeight;

        @JsonProperty("entered_weight")
        private String enteredWeight;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("can_ship")
        private boolean canShip;
    }
}
