package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.CountryDto;
import com.woodmistri.shiprocketmock.dtos.common.CountryZoneDto;
import com.woodmistri.shiprocketmock.dtos.common.PostcodeLocalityDto;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.CountryRepository;
import com.woodmistri.shiprocketmock.repo.CountryZoneRepository;
import com.woodmistri.shiprocketmock.repo.PostcodeLocalityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReferenceDataFacade {

    private final CountryRepository countryRepository;
    private final CountryZoneRepository countryZoneRepository;
    private final PostcodeLocalityRepository postcodeLocalityRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public List<CountryDto> findAllCountries() {
        return persistenceMapper.toCountryDtos(countryRepository.findAllByOrderByIdAsc());
    }

    @Transactional(readOnly = true)
    public List<CountryZoneDto> findZonesByCountryId(Long countryId) {
        return persistenceMapper.toCountryZoneDtos(countryZoneRepository.findByCountryIdOrderByIdAsc(countryId));
    }

    @Transactional(readOnly = true)
    public Optional<PostcodeLocalityDto> findByPostcode(String postcode) {
        return postcodeLocalityRepository.findByPostcode(postcode).map(persistenceMapper::toDto);
    }
}
