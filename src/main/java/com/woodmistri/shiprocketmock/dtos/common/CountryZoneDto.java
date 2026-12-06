package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

@Data
public class CountryZoneDto {
    private Long id;
    private Long countryId;
    private String code;
    private String stateCode;
    private String name;
    private int status = 1;
}
