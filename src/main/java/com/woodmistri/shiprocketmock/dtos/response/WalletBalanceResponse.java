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
public class WalletBalanceResponse {
    private WalletData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WalletData {
        @JsonProperty("balance_amount")
        private String balanceAmount;
    }
}
