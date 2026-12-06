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
public class CountryListResponse {
    private int status;
    private List<CountryItem> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CountryItem {
        private Long id;
        private String name;

        @JsonProperty("iso_code_2")
        private String isoCode2;

        @JsonProperty("iso_code_3")
        private String isoCode3;

        @JsonProperty("isd_code")
        private String isdCode;

        @JsonProperty("address_format")
        private String addressFormat;

        @JsonProperty("postcode_required")
        private int postcodeRequired;

        private int status;
    }
}
