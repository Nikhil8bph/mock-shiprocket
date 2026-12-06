package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NdrActionRequest {
    private String action;
    private String comments;
    private String phone;

    @JsonProperty("proof_audio")
    private String proofAudio;

    @JsonProperty("proof_image")
    private String proofImage;

    private String remarks;
    private String address1;
    private String address2;

    @JsonProperty("deferred_date")
    private String deferredDate;
}
