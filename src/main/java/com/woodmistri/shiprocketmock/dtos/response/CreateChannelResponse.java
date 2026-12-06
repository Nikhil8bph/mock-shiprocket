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
public class CreateChannelResponse {
    @JsonProperty("channel_id")
    private Long channelId;

    private String name;

    @JsonProperty("brand_name")
    private String brandName;

    @JsonProperty("base_channel_code")
    private String baseChannelCode;

    private int status;

    @JsonProperty("company_id")
    private Long companyId;

    @JsonProperty("created_at")
    private String createdAt;
}
