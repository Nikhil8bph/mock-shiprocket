package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sr_postcode_localities")
public class PostcodeLocalityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String postcode;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(nullable = false, length = 120)
    private String state;

    @Column(name = "state_code", nullable = false, length = 20)
    private String stateCode;

    @Column(nullable = false, length = 30)
    private String longitude;

    @Column(nullable = false, length = 30)
    private String latitude;

    @Column(name = "localities_csv", nullable = false, length = 500)
    private String localitiesCsv;
}
