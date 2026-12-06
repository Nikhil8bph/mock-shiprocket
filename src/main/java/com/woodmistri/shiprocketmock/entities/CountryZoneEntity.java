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
@Table(name = "sr_country_zones")
public class CountryZoneEntity {

    @Id
    private Long id;

    @Column(name = "country_id", nullable = false)
    private Long countryId;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(name = "state_code", length = 20)
    private String stateCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int status = 1;
}
