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
public class PostcodeDetailsResponse {
    private boolean success;

    @JsonProperty("postcode_details")
    private PostcodeDetails postcodeDetails;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PostcodeDetails {
        private String postcode;
        private String city;
        private List<String> locality;
        private String state;

        @JsonProperty("state_code")
        private String stateCode;

        private String longitude;
        private String latitude;
    }
}
