package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.TrackingActivityDto;
import com.woodmistri.shiprocketmock.entities.TrackingActivityEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.TrackingActivityRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TrackingFacade {

    private final TrackingActivityRepository trackingActivityRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public List<TrackingActivityDto> findByShipmentId(Long shipmentId) {
        return persistenceMapper.toTrackingActivityDtos(
                trackingActivityRepository.findByShipmentIdOrderByIdDesc(shipmentId));
    }

    @Transactional(readOnly = true)
    public List<TrackingActivityDto> findByAwbCode(String awbCode) {
        return persistenceMapper.toTrackingActivityDtos(
                trackingActivityRepository.findByAwbCodeOrderByIdDesc(awbCode));
    }

    @Transactional
    public TrackingActivityDto recordActivity(
            Long shipmentId,
            String awbCode,
            String statusCode,
            String srStatus,
            String srStatusLabel,
            String activity,
            String location) {
        TrackingActivityEntity entity = new TrackingActivityEntity();
        entity.setShipmentId(shipmentId);
        entity.setAwbCode(awbCode);
        entity.setActivityDate(SandboxUtils.formatSqlNow());
        entity.setStatusCode(statusCode);
        entity.setSrStatus(srStatus);
        entity.setSrStatusLabel(srStatusLabel);
        entity.setActivity(activity);
        entity.setLocation(location != null && !location.isBlank() ? location : "Shiprocket Hub");
        entity.setCreatedAt(SandboxUtils.nowIst());
        return persistenceMapper.toDto(trackingActivityRepository.save(entity));
    }
}
