package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.CountryZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CountryZoneRepository extends JpaRepository<CountryZoneEntity, Long> {
    List<CountryZoneEntity> findByCountryIdOrderByIdAsc(Long countryId);
}
