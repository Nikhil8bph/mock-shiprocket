package com.woodmistri.shiprocketmock.dtos.response;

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
public class PickupGenerateResponse {
    @JsonProperty("pickup_status")
    private int pickupStatus;

    private PickupData response;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PickupData {
        @JsonProperty("pickup_scheduled_date")
        private String pickupScheduledDate;

        @JsonProperty("pickup_token_number")
        private String pickupTokenNumber;

        private int status;
        private String others;

        @JsonProperty("pickup_generated_date")
        private AssignedDateTime pickupGeneratedDate;

        private String data;
    }
}
