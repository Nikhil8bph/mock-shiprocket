package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LinkListingRequest {
    @JsonProperty("product_id")
    private Object productId;

    @JsonProperty("listing_id")
    private Object listingId;

    @JsonProperty("ID")
    private Object altListingId;
}
