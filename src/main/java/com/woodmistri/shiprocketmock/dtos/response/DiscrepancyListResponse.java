package com.woodmistri.shiprocketmock.dtos.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscrepancyListResponse {
    private int status;
    private List<DiscrepancyItem> data;

    @JsonProperty("upper_fold_text")
    private String upperFoldText;

    @JsonProperty("lower_fild_text")
    private String lowerFildText;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiscrepancyItem {
        private Long id;

        @JsonProperty("order_id")
        private Long orderId;

        @JsonProperty("awb_code")
        private String awbCode;

        @JsonProperty("entered_weight")
        private double enteredWeight;

        @JsonProperty("charged_weight")
        private double chargedWeight;

        @JsonProperty("discrepancy_amount")
        private BigDecimal discrepancyAmount;

        private String status;
        private String description;

        @JsonProperty("created_at")
        private String createdAt;
    }
}
