package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.OrderDto;
import com.woodmistri.shiprocketmock.dtos.common.OrderItemDto;
import com.woodmistri.shiprocketmock.dtos.common.ShipmentDto;
import com.woodmistri.shiprocketmock.entities.OrderEntity;
import com.woodmistri.shiprocketmock.entities.OrderItemEntity;
import com.woodmistri.shiprocketmock.entities.ShipmentEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.OrderItemRepository;
import com.woodmistri.shiprocketmock.repo.OrderRepository;
import com.woodmistri.shiprocketmock.repo.OrderSpecifications;
import com.woodmistri.shiprocketmock.repo.ShipmentRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrderFacade {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShipmentRepository shipmentRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional
    public OrderDto createOrderWithShipment(OrderDto orderDto, ShipmentDto initialShipmentDto) {
        LocalDateTime now = SandboxUtils.nowIst();
        OrderEntity orderEntity = persistenceMapper.toEntity(orderDto);
        if (orderEntity.getCreatedAt() == null) {
            orderEntity.setCreatedAt(now);
        }
        orderEntity.setUpdatedAt(now);

        OrderEntity savedOrder = orderRepository.save(orderEntity);

        for (OrderItemDto itemDto : orderDto.getItems()) {
            OrderItemEntity itemEntity = persistenceMapper.toEntity(itemDto);
            itemEntity.setOrder(savedOrder);
            if (itemEntity.getCreatedAt() == null) {
                itemEntity.setCreatedAt(now);
            }
            OrderItemEntity savedItem = orderItemRepository.save(itemEntity);
            if (savedItem.getChannelOrderProductId() == null) {
                savedItem.setChannelOrderProductId(String.valueOf(savedItem.getId()));
                savedItem = orderItemRepository.save(savedItem);
            }
            savedOrder.getItems().add(savedItem);
        }

        if (initialShipmentDto != null) {
            ShipmentEntity shipmentEntity = persistenceMapper.toEntity(initialShipmentDto);
            shipmentEntity.setOrder(savedOrder);
            if (shipmentEntity.getCreatedAt() == null) {
                shipmentEntity.setCreatedAt(now);
            }
            shipmentEntity.setUpdatedAt(now);
            ShipmentEntity savedShipment = shipmentRepository.save(shipmentEntity);
            savedOrder.getShipments().add(savedShipment);
        }

        return persistenceMapper.toDto(savedOrder);
    }

    @Transactional
    public OrderDto saveOrder(OrderDto orderDto) {
        LocalDateTime now = SandboxUtils.nowIst();
        OrderEntity entity = orderDto.getId() != null
                ? orderRepository.findById(orderDto.getId()).orElseGet(() -> persistenceMapper.toEntity(orderDto))
                : persistenceMapper.toEntity(orderDto);

        OrderEntity updated = persistenceMapper.toEntity(orderDto);
        updated.setCreatedAt(entity.getCreatedAt() != null ? entity.getCreatedAt() : now);
        updated.setUpdatedAt(now);
        updated.setItems(entity.getItems());
        updated.setShipments(entity.getShipments());
        OrderEntity saved = orderRepository.save(updated);
        return persistenceMapper.toDto(saved);
    }

    @Transactional
    public OrderDto replaceOrderItemsAndSave(OrderDto orderDto, List<OrderItemDto> newItems) {
        LocalDateTime now = SandboxUtils.nowIst();
        OrderEntity entity = orderRepository.findById(orderDto.getId())
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderDto.getId()));

        OrderEntity mapped = persistenceMapper.toEntity(orderDto);
        mapped.setCreatedAt(entity.getCreatedAt());
        mapped.setUpdatedAt(now);
        mapped.getItems().clear();
        mapped.getItems().addAll(entity.getItems());
        mapped.getShipments().addAll(entity.getShipments());

        if (newItems != null && !newItems.isEmpty()) {
            entity.getItems().clear();
            orderRepository.saveAndFlush(entity);
            mapped.getItems().clear();
            for (OrderItemDto itemDto : newItems) {
                OrderItemEntity itemEntity = persistenceMapper.toEntity(itemDto);
                itemEntity.setOrder(mapped);
                itemEntity.setCreatedAt(now);
                mapped.getItems().add(itemEntity);
            }
        }
        OrderEntity saved = orderRepository.save(mapped);
        return persistenceMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public Optional<OrderDto> findByCompanyIdAndId(Long companyId, Long id) {
        return orderRepository.findByCompanyIdAndId(companyId, id)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<OrderDto> findByCompanyIdAndChannelOrderId(Long companyId, String channelOrderId) {
        return orderRepository.findByCompanyIdAndChannelOrderId(companyId, channelOrderId)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public boolean existsByCompanyIdAndChannelOrderId(Long companyId, String channelOrderId) {
        return orderRepository.existsByCompanyIdAndChannelOrderId(companyId, channelOrderId);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return orderRepository.count();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findByCompanyIdAndIds(Long companyId, List<Long> ids) {
        return persistenceMapper.toOrderDtos(orderRepository.findByCompanyIdAndIdIn(companyId, ids));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findInternationalOrders(Long companyId) {
        return persistenceMapper.toOrderDtos(orderRepository.findByCompanyIdAndIsInternational(companyId, 1));
    }

    @Transactional(readOnly = true)
    public Page<OrderDto> searchOrders(
            Long companyId,
            Boolean returnOrdersOnly,
            String filterBy,
            String filterValue,
            String search,
            String pickupLocation,
            Long channelId,
            Integer fbs,
            Integer fbsAllOrders,
            String fromDate,
            String toDate,
            String updatedFrom,
            String updatedTo,
            Pageable pageable) {
        Specification<OrderEntity> spec = OrderSpecifications.filterOrders(
                companyId, returnOrdersOnly, filterBy, filterValue, search,
                pickupLocation, channelId, fbs, fbsAllOrders,
                fromDate, toDate, updatedFrom, updatedTo);
        return orderRepository.findAll(spec, pageable).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<OrderItemDto> findOrderItem(Long orderProductId, Long orderId) {
        return orderItemRepository.findByIdAndOrderId(orderProductId, orderId)
                .map(persistenceMapper::toDto);
    }

    @Transactional
    public OrderItemDto saveOrderItem(Long orderId, OrderItemDto itemDto) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        OrderItemEntity entity = persistenceMapper.toEntity(itemDto);
        entity.setOrder(order);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(orderItemRepository.save(entity));
    }
}
