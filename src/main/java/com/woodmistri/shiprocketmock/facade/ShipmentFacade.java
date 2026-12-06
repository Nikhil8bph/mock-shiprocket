package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.ShipmentDto;
import com.woodmistri.shiprocketmock.entities.OrderEntity;
import com.woodmistri.shiprocketmock.entities.ShipmentEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.OrderRepository;
import com.woodmistri.shiprocketmock.repo.ShipmentRepository;
import com.woodmistri.shiprocketmock.repo.ShipmentSpecifications;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentFacade {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public Optional<ShipmentDto> findByCompanyIdAndId(Long companyId, Long id) {
        return shipmentRepository.findByCompanyIdAndId(companyId, id)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentDto> findByCompanyIdAndAwb(Long companyId, String awb) {
        return shipmentRepository.findByCompanyIdAndAwbCode(companyId, awb)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentDto> findByAwb(String awb) {
        return shipmentRepository.findByAwbCode(awb)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<ShipmentDto> findByCompanyIdAndOrderId(Long companyId, Long orderId) {
        return persistenceMapper.toShipmentDtos(shipmentRepository.findByCompanyIdAndOrderId(companyId, orderId));
    }

    @Transactional(readOnly = true)
    public List<ShipmentDto> findByCompanyIdAndIds(Long companyId, List<Long> ids) {
        return persistenceMapper.toShipmentDtos(shipmentRepository.findByCompanyIdAndIdIn(companyId, ids));
    }

    @Transactional(readOnly = true)
    public List<ShipmentDto> findByCompanyIdAndAwbs(Long companyId, List<String> awbs) {
        return persistenceMapper.toShipmentDtos(shipmentRepository.findByCompanyIdAndAwbCodeIn(companyId, awbs));
    }

    @Transactional(readOnly = true)
    public Page<ShipmentDto> searchShipments(Long companyId, String status, String awb, Long orderId, Pageable pageable) {
        return shipmentRepository.findAll(
                ShipmentSpecifications.filterShipments(companyId, status, awb, orderId), pageable)
                .map(persistenceMapper::toDto);
    }

    @Transactional
    public ShipmentDto saveShipment(ShipmentDto dto) {
        OrderEntity order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new IllegalStateException("Order not found: " + dto.getOrderId()));
        ShipmentEntity entity = persistenceMapper.toEntity(dto);
        entity.setOrder(order);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(shipmentRepository.save(entity));
    }
}
