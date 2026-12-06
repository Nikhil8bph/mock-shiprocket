package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

@Data
public class PostcodeLocalityDto {
    private Long id;
    private String postcode;
    private String city;
    private String state;
    private String stateCode;
    private String longitude;
    private String latitude;
    private String localitiesCsv;
}
