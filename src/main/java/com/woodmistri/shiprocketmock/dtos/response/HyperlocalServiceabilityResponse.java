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
public class HyperlocalServiceabilityResponse {
    private boolean status;
    private List<HyperlocalCourierRate> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HyperlocalCourierRate {
        @JsonProperty("courier_name")
        private String courierName;

        private String rates;
    }
}
