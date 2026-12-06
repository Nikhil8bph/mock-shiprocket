package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.PostcodeLocalityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostcodeLocalityRepository extends JpaRepository<PostcodeLocalityEntity, Long> {
    Optional<PostcodeLocalityEntity> findByPostcode(String postcode);
}
