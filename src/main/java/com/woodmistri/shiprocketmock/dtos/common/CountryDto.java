package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

@Data
public class CountryDto {
    private Long id;
    private String name;
    private String isoCode2;
    private String isoCode3;
    private String isdCode;
    private String addressFormat;
    private int postcodeRequired = 1;
    private int status = 1;
}
