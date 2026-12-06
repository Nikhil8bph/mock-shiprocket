package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sr_countries")
public class CountryEntity {

    @Id
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "iso_code_2", nullable = false, length = 5)
    private String isoCode2;

    @Column(name = "iso_code_3", nullable = false, length = 5)
    private String isoCode3;

    @Column(name = "isd_code", nullable = false, length = 15)
    private String isdCode;

    @Column(name = "address_format", length = 255)
    private String addressFormat;

    @Column(name = "postcode_required", nullable = false)
    private int postcodeRequired = 1;

    @Column(nullable = false)
    private int status = 1;
}
