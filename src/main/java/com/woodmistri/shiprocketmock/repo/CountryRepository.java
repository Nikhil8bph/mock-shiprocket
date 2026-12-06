package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.CountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CountryRepository extends JpaRepository<CountryEntity, Long> {
    List<CountryEntity> findAllByOrderByIdAsc();
}
