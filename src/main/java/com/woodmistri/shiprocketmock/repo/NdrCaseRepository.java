package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.NdrCaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NdrCaseRepository extends JpaRepository<NdrCaseEntity, Long> {
    Page<NdrCaseEntity> findAllByOrderByIdDesc(Pageable pageable);
    List<NdrCaseEntity> findByAwbCodeOrderByIdDesc(String awbCode);

    @Query("SELECT n FROM NdrCaseEntity n WHERE (:from IS NULL OR n.createdAt >= :from) AND (:to IS NULL OR n.createdAt <= :to) ORDER BY n.id DESC")
    Page<NdrCaseEntity> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to, Pageable pageable);
}
