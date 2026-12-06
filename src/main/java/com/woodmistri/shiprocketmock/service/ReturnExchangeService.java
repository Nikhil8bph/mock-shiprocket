package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.CreateExchangeOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.OrderItemRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.ChannelFacade;
import com.woodmistri.shiprocketmock.facade.CourierFacade;
import com.woodmistri.shiprocketmock.facade.OrderFacade;
import com.woodmistri.shiprocketmock.facade.PickupLocationFacade;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReturnExchangeService {

    private final OrderFacade orderFacade;
    private final ChannelFacade channelFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final CourierFacade courierFacade;
    private final ApiMapper apiMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderCreateResponse createReturnOrder(AuthUserPrincipal principal, CreateReturnOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String channelOrderId = req != null ? SandboxUtils.safeString(req.getOrderId()) : null;
        ShiprocketValidation.requireNonBlank(channelOrderId, "order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupCustomerName() : null, "pickup_customer_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupAddress() : null, "pickup_address", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupCity() : null, "pickup_city", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupState() : null, "pickup_state", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupCountry() : null, "pickup_country", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getPickupPincode() : null, "pickup_pincode", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCustomerName() : null, "shipping_customer_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingAddress() : null, "shipping_address", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCity() : null, "shipping_city", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingState() : null, "shipping_state", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCountry() : null, "shipping_country", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getShippingPincode() : null, "shipping_pincode", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getOrderItems() : null, "order_items", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (orderFacade.existsByCompanyIdAndChannelOrderId(companyId, channelOrderId)) {
            throw new ValidationApiException("Return Order ID already exists",
                    Map.of("order_id", List.of("Order with order_id '" + channelOrderId + "' already exists.")));
        }

        ChannelDto channel = resolveChannel(companyId, SandboxUtils.parseFlexibleLong(req.getChannelId(), null));
        OrderDto dto = buildReturnOrderDto(companyId, principal.getCompanyName(), channel, req);
        ShipmentDto shipment = buildShipmentDto(companyId, dto.getWeightKg(), dto.getLengthCm(), dto.getBreadthCm(), dto.getHeightCm());
        OrderDto saved = orderFacade.createOrderWithShipment(dto, shipment);
        Long shipmentId = saved.getShipments().isEmpty() ? null : saved.getShipments().get(0).getId();

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "RETURN_ORDER_CREATED",
                String.valueOf(saved.getId()),
                "Return Order Created #" + saved.getChannelOrderId(),
                "Return order #" + saved.getId() + " created for customer " + saved.getBillingCustomerName()
                        + " (" + saved.getPickupPincode() + " -> " + saved.getShippingPincode() + ")"));

        return OrderCreateResponse.builder()
                .orderId(saved.getId())
                .shipmentId(shipmentId)
                .status(saved.getStatus())
                .statusCode(saved.getStatusCode())
                .companyName(saved.getCompanyName())
                .build();
    }

    @Transactional
    public ExchangeOrderResponse createExchangeOrder(AuthUserPrincipal principal, CreateExchangeOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getExchangeOrderId() : null, "exchange_order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getReturnOrderId() : null, "return_order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBuyerShippingFirstName() : null, "buyer_shipping_first_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBuyerShippingAddress() : null, "buyer_shipping_address", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBuyerPickupFirstName() : null, "buyer_pickup_first_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBuyerPickupAddress() : null, "buyer_pickup_address", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getOrderItems() : null, "order_items", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (orderFacade.existsByCompanyIdAndChannelOrderId(companyId, req.getExchangeOrderId().trim())
                || orderFacade.existsByCompanyIdAndChannelOrderId(companyId, req.getReturnOrderId().trim())) {
            throw new ValidationApiException("Duplicate exchange or return order_id",
                    Map.of("exchange_order_id", List.of("Exchange or return order_id already exists.")));
        }

        ChannelDto channel = resolveChannel(companyId, SandboxUtils.parseFlexibleLong(req.getChannelId(), null));
        CourierDto defaultCourier = courierFacade.findActiveCouriers().stream().findFirst().orElse(null);

        // 1. Forward leg
        OrderDto fwdDto = new OrderDto();
        fwdDto.setCompanyId(companyId);
        fwdDto.setChannelId(channel.getId());
        fwdDto.setChannelName(channel.getName());
        fwdDto.setBaseChannelCode(channel.getBaseChannelCode());
        fwdDto.setChannelOrderId(req.getExchangeOrderId().trim());
        fwdDto.setOrderDate(req.getOrderDate() != null ? req.getOrderDate().trim() : SandboxUtils.formatSqlNow());
        fwdDto.setCompanyName(principal.getCompanyName());
        fwdDto.setPickupLocation("Primary");
        fwdDto.setPickupLocationId(SandboxUtils.parseFlexibleLong(req.getSellerPickupLocationId(), null));
        fwdDto.setPickupPincode("110002");
        fwdDto.setBillingCustomerName(req.getBuyerShippingFirstName().trim());
        fwdDto.setBillingLastName(SandboxUtils.safeString(req.getBuyerShippingLastName()));
        fwdDto.setBillingAddress(req.getBuyerShippingAddress().trim());
        fwdDto.setBillingAddress2(SandboxUtils.safeString(req.getBuyerShippingAddress2()));
        fwdDto.setBillingCity(SandboxUtils.safeString(req.getBuyerShippingCity()));
        fwdDto.setBillingState(SandboxUtils.safeString(req.getBuyerShippingState()));
        fwdDto.setBillingCountry(SandboxUtils.safeString(req.getBuyerShippingCountry()));
        fwdDto.setBillingPincode(SandboxUtils.safeString(req.getBuyerShippingPincode()));
        fwdDto.setBillingEmail(SandboxUtils.safeString(req.getBuyerShippingEmail()));
        fwdDto.setBillingPhone(SandboxUtils.safeString(req.getBuyerShippingPhone()));
        fwdDto.setShippingIsBilling(true);
        fwdDto.setShippingCustomerName(fwdDto.getBillingCustomerName());
        fwdDto.setShippingLastName(fwdDto.getBillingLastName());
        fwdDto.setShippingAddress(fwdDto.getBillingAddress());
        fwdDto.setShippingAddress2(fwdDto.getBillingAddress2());
        fwdDto.setShippingCity(fwdDto.getBillingCity());
        fwdDto.setShippingState(fwdDto.getBillingState());
        fwdDto.setShippingCountry(fwdDto.getBillingCountry());
        fwdDto.setShippingPincode(fwdDto.getBillingPincode());
        fwdDto.setShippingEmail(fwdDto.getBillingEmail());
        fwdDto.setShippingPhone(fwdDto.getBillingPhone());
        fwdDto.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod().trim() : "Prepaid");
        BigDecimal subTotal = SandboxUtils.parseFlexibleDecimal(req.getSubTotal(), BigDecimal.ZERO);
        fwdDto.setSubTotal(subTotal);
        fwdDto.setTotal(subTotal);
        fwdDto.setLengthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getExchangeLength(), 10.0)));
        fwdDto.setBreadthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getExchangeBreadth(), 10.0)));
        fwdDto.setHeightCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getExchangeHeight(), 10.0)));
        fwdDto.setWeightKg(Math.max(0.05, SandboxUtils.parseFlexibleDouble(req.getExchangeWeight(), 0.5)));
        fwdDto.setStatus("NEW");
        fwdDto.setStatusCode(1);
        fwdDto.setReturnOrder(false);
        for (OrderItemRequest itemReq : req.getOrderItems()) {
            fwdDto.getItems().add(apiMapper.toOrderItemDto(itemReq));
        }

        ShipmentDto fwdShip = buildShipmentDto(companyId, fwdDto.getWeightKg(), fwdDto.getLengthCm(), fwdDto.getBreadthCm(), fwdDto.getHeightCm());
        if (defaultCourier != null) {
            fwdShip.setCourierCompanyId(defaultCourier.getId());
            fwdShip.setCourierName(defaultCourier.getName());
        }
        fwdShip.setAwbCode(SandboxUtils.generateNumericAwb());
        fwdShip.setStatus("AWB ASSIGNED");
        fwdShip.setStatusCode(2);
        OrderDto savedFwd = orderFacade.createOrderWithShipment(fwdDto, fwdShip);
        ShipmentDto savedFwdShip = savedFwd.getShipments().get(0);

        // 2. Return leg
        OrderDto retDto = new OrderDto();
        retDto.setCompanyId(companyId);
        retDto.setChannelId(channel.getId());
        retDto.setChannelName(channel.getName());
        retDto.setBaseChannelCode(channel.getBaseChannelCode());
        retDto.setChannelOrderId(req.getReturnOrderId().trim());
        retDto.setOrderDate(req.getOrderDate() != null ? req.getOrderDate().trim() : SandboxUtils.formatSqlNow());
        retDto.setCompanyName(principal.getCompanyName());
        retDto.setPickupLocation("Buyer Pickup");
        retDto.setPickupPincode(SandboxUtils.safeString(req.getBuyerPickupPincode()));
        retDto.setBillingCustomerName(req.getBuyerPickupFirstName().trim());
        retDto.setBillingLastName(SandboxUtils.safeString(req.getBuyerPickupLastName()));
        retDto.setBillingAddress(req.getBuyerPickupAddress().trim());
        retDto.setBillingAddress2(SandboxUtils.safeString(req.getBuyerPickupAddress2()));
        retDto.setBillingCity(SandboxUtils.safeString(req.getBuyerPickupCity()));
        retDto.setBillingState(SandboxUtils.safeString(req.getBuyerPickupState()));
        retDto.setBillingCountry(SandboxUtils.safeString(req.getBuyerPickupCountry()));
        retDto.setBillingPincode(SandboxUtils.safeString(req.getBuyerPickupPincode()));
        retDto.setBillingEmail(SandboxUtils.safeString(req.getBuyerPickupEmail()));
        retDto.setBillingPhone(SandboxUtils.safeString(req.getBuyerPickupPhone()));
        retDto.setShippingCustomerName(principal.getCompanyName());
        retDto.setShippingAddress("Seller Warehouse");
        retDto.setShippingCity("New Delhi");
        retDto.setShippingState("Delhi");
        retDto.setShippingCountry("India");
        retDto.setShippingPincode("110002");
        retDto.setPaymentMethod("Prepaid");
        retDto.setSubTotal(subTotal);
        retDto.setTotal(subTotal);
        retDto.setLengthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getReturnLength(), 10.0)));
        retDto.setBreadthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getReturnBreadth(), 10.0)));
        retDto.setHeightCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getReturnHeight(), 10.0)));
        retDto.setWeightKg(Math.max(0.05, SandboxUtils.parseFlexibleDouble(req.getReturnWeight(), 0.5)));
        retDto.setStatus("RETURN PENDING");
        retDto.setStatusCode(21);
        retDto.setReturnOrder(true);
        retDto.setReturnReason(SandboxUtils.safeString(req.getReturnReason()));
        for (OrderItemRequest itemReq : req.getOrderItems()) {
            retDto.getItems().add(apiMapper.toOrderItemDto(itemReq));
        }

        ShipmentDto retShip = buildShipmentDto(companyId, retDto.getWeightKg(), retDto.getLengthCm(), retDto.getBreadthCm(), retDto.getHeightCm());
        if (defaultCourier != null) {
            retShip.setCourierCompanyId(defaultCourier.getId());
            retShip.setCourierName(defaultCourier.getName());
        }
        retShip.setReturnAwbCode(SandboxUtils.generateNumericAwb());
        retShip.setAwbCode(retShip.getReturnAwbCode());
        retShip.setStatus("RETURN PENDING");
        retShip.setStatusCode(21);
        OrderDto savedRet = orderFacade.createOrderWithShipment(retDto, retShip);
        ShipmentDto savedRetShip = savedRet.getShipments().get(0);

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "EXCHANGE_ORDER_CREATED",
                savedFwd.getId() + "/" + savedRet.getId(),
                "Exchange Order Created (" + req.getExchangeOrderId() + " / " + req.getReturnOrderId() + ")",
                "Forward Order #" + savedFwd.getId() + " (AWB: " + savedFwdShip.getAwbCode() + ")\n"
                        + "Return Order #" + savedRet.getId() + " (AWB: " + savedRetShip.getAwbCode() + ")"));

        return ExchangeOrderResponse.builder()
                .success(true)
                .data(ExchangeOrderResponse.ExchangeData.builder()
                        .forwardOrders(ExchangeOrderResponse.OrderLeg.builder()
                                .orderId(savedFwd.getId())
                                .channelOrderId(savedFwd.getChannelOrderId())
                                .shipmentId(savedFwdShip.getId())
                                .status(savedFwd.getStatus())
                                .statusCode(savedFwd.getStatusCode())
                                .awbCode(savedFwdShip.getAwbCode())
                                .courierCompanyId(savedFwdShip.getCourierCompanyId() != null ? String.valueOf(savedFwdShip.getCourierCompanyId()) : "")
                                .courierName(savedFwdShip.getCourierName())
                                .build())
                        .returnOrders(ExchangeOrderResponse.OrderLeg.builder()
                                .orderId(savedRet.getId())
                                .channelOrderId(savedRet.getChannelOrderId())
                                .shipmentId(savedRetShip.getId())
                                .status(savedRet.getStatus())
                                .statusCode(savedRet.getStatusCode())
                                .awbCode(savedRetShip.getAwbCode())
                                .courierCompanyId(savedRetShip.getCourierCompanyId() != null ? String.valueOf(savedRetShip.getCourierCompanyId()) : "")
                                .courierName(savedRetShip.getCourierName())
                                .build())
                        .build())
                .build();
    }

    @Transactional
    public UpdateReturnOrderResponse updateReturnOrder(AuthUserPrincipal principal, UpdateReturnOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String rawOrderId = req != null ? SandboxUtils.safeString(req.getOrderId()) : null;
        ShiprocketValidation.requireNonBlank(rawOrderId, "order_id", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getAction() : null, "action", errors);
        ShiprocketValidation.throwIfAny(errors);

        Long numericId = SandboxUtils.parseFlexibleLong(rawOrderId, null);
        Optional<OrderDto> found = numericId != null
                ? orderFacade.findByCompanyIdAndId(companyId, numericId)
                : Optional.empty();
        if (found.isEmpty()) {
            found = orderFacade.findByCompanyIdAndChannelOrderId(companyId, rawOrderId);
        }
        OrderDto order = found.orElseThrow(() -> new ResourceNotFoundException("Return order not found: " + rawOrderId));

        UpdateReturnOrderResponse.UpdateReturnOrderResponseBuilder builder = UpdateReturnOrderResponse.builder();
        if (req.getAction().contains("product_details")) {
            if (req.getLength() != null) {
                order.setLengthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getLength(), order.getLengthCm())));
            }
            if (req.getBreadth() != null) {
                order.setBreadthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getBreadth(), order.getBreadthCm())));
            }
            if (req.getHeight() != null) {
                order.setHeightCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getHeight(), order.getHeightCm())));
            }
            if (req.getWeight() != null) {
                order.setWeightKg(Math.max(0.05, SandboxUtils.parseFlexibleDouble(req.getWeight(), order.getWeightKg())));
            }
            builder.productDetails(UpdateReturnOrderResponse.ActionResult.builder()
                    .success(true)
                    .msg("Product details updated successfully.")
                    .build());
        }

        if (req.getAction().contains("warehouse_address")) {
            Long whId = SandboxUtils.parseFlexibleLong(req.getReturnWarehouseId(), null);
            PickupLocationDto pickup = whId != null
                    ? pickupLocationFacade.findByCompanyIdAndId(companyId, whId).orElse(null)
                    : (req.getPickupLocation() != null
                        ? pickupLocationFacade.findByCompanyIdAndName(companyId, req.getPickupLocation()).orElse(null)
                        : null);
            if (pickup == null) {
                throw new ValidationApiException("Return warehouse not found",
                        Map.of("return_warehouse_id", List.of("Invalid return_warehouse_id")));
            }
            order.setPickupLocationId(pickup.getId());
            order.setShippingCustomerName(pickup.getName());
            order.setShippingAddress(pickup.getAddress());
            order.setShippingCity(pickup.getCity());
            order.setShippingState(pickup.getState());
            order.setShippingCountry(pickup.getCountry());
            order.setShippingPincode(pickup.getPinCode());
            order.setShippingPhone(pickup.getPhone());
            builder.returnWarehouseAddress(UpdateReturnOrderResponse.ActionResult.builder()
                    .success(true)
                    .msg("Return warehouse address updated successfully.")
                    .build());
        }

        orderFacade.saveOrder(order);
        return builder.build();
    }

    @Transactional(readOnly = true)
    public OrderListResponse getAllReturnOrders(AuthUserPrincipal principal, Integer page, Integer perPage, String from, String to) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Page<OrderDto> result = orderFacade.searchOrders(
                principal.getCompanyId(), true, null, null, null,
                null, null, null, null, from, to, null, null,
                PageRequest.of(pageNum - 1, size, Sort.by(Sort.Direction.DESC, "id")));

        return OrderListResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toOrderSummary).toList())
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }

    private OrderDto buildReturnOrderDto(Long companyId, String companyName, ChannelDto channel, CreateReturnOrderRequest req) {
        OrderDto dto = new OrderDto();
        dto.setCompanyId(companyId);
        dto.setChannelId(channel.getId());
        dto.setChannelName(channel.getName());
        dto.setBaseChannelCode(channel.getBaseChannelCode());
        dto.setChannelOrderId(SandboxUtils.safeString(req.getOrderId()));
        dto.setOrderDate(req.getOrderDate() != null ? req.getOrderDate().trim() : SandboxUtils.formatSqlNow());
        dto.setCompanyName(req.getCompanyName() != null ? req.getCompanyName().trim() : companyName);
        dto.setPickupLocation("Customer Pickup");
        dto.setPickupPincode(SandboxUtils.safeString(req.getPickupPincode()));
        dto.setBillingCustomerName(req.getPickupCustomerName().trim());
        dto.setBillingLastName(SandboxUtils.safeString(req.getPickupLastName()));
        dto.setBillingAddress(req.getPickupAddress().trim());
        dto.setBillingAddress2(SandboxUtils.safeString(req.getPickupAddress2()));
        dto.setBillingIsdCode(SandboxUtils.safeString(req.getPickupIsdCode()));
        dto.setBillingCity(req.getPickupCity().trim());
        dto.setBillingState(req.getPickupState().trim());
        dto.setBillingCountry(req.getPickupCountry().trim());
        dto.setBillingPincode(SandboxUtils.safeString(req.getPickupPincode()));
        dto.setBillingEmail(SandboxUtils.safeString(req.getPickupEmail()));
        dto.setBillingPhone(SandboxUtils.safeString(req.getPickupPhone()));
        dto.setShippingIsBilling(false);
        dto.setShippingCustomerName(req.getShippingCustomerName().trim());
        dto.setShippingLastName(SandboxUtils.safeString(req.getShippingLastName()));
        dto.setShippingAddress(req.getShippingAddress().trim());
        dto.setShippingAddress2(SandboxUtils.safeString(req.getShippingAddress2()));
        dto.setShippingIsdCode(SandboxUtils.safeString(req.getShippingIsdCode()));
        dto.setShippingCity(req.getShippingCity().trim());
        dto.setShippingState(req.getShippingState().trim());
        dto.setShippingCountry(req.getShippingCountry().trim());
        dto.setShippingPincode(SandboxUtils.safeString(req.getShippingPincode()));
        dto.setShippingEmail(SandboxUtils.safeString(req.getShippingEmail()));
        dto.setShippingPhone(SandboxUtils.safeString(req.getShippingPhone()));
        dto.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod().trim() : "Prepaid");
        BigDecimal subTotal = SandboxUtils.parseFlexibleDecimal(req.getSubTotal(), BigDecimal.ZERO);
        dto.setSubTotal(subTotal);
        dto.setTotalDiscount(SandboxUtils.parseFlexibleDecimal(req.getTotalDiscount(), BigDecimal.ZERO));
        dto.setTotal(subTotal);
        dto.setLengthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getLength(), 10.0)));
        dto.setBreadthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getBreadth(), 10.0)));
        dto.setHeightCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getHeight(), 10.0)));
        dto.setWeightKg(Math.max(0.05, SandboxUtils.parseFlexibleDouble(req.getWeight(), 0.5)));
        dto.setStatus("RETURN PENDING");
        dto.setStatusCode(21);
        dto.setReturnOrder(true);
        dto.setReturnReason(SandboxUtils.safeString(req.getReturnReason()));
        for (OrderItemRequest itemReq : req.getOrderItems()) {
            dto.getItems().add(apiMapper.toOrderItemDto(itemReq));
        }
        return dto;
    }

    private ShipmentDto buildShipmentDto(Long companyId, double weight, double length, double breadth, double height) {
        ShipmentDto s = new ShipmentDto();
        s.setCompanyId(companyId);
        s.setStatus("RETURN PENDING");
        s.setStatusCode(21);
        s.setWeight(weight);
        s.setLengthCm(length);
        s.setBreadthCm(breadth);
        s.setHeightCm(height);
        s.setDimensions(length + "x" + breadth + "x" + height);
        s.setVolumetricWeight(Math.round(((length * breadth * height) / 5000.0) * 100.0) / 100.0);
        s.setCourierName("");
        s.setAwbCode("");
        s.setReturnAwbCode("");
        s.setEtd("NA");
        return s;
    }

    private ChannelDto resolveChannel(Long companyId, Long channelId) {
        if (channelId != null) {
            Optional<ChannelDto> byId = channelFacade.findByCompanyIdAndId(companyId, channelId);
            if (byId.isPresent()) {
                return byId.get();
            }
        }
        List<ChannelDto> channels = channelFacade.findByCompanyId(companyId);
        if (!channels.isEmpty()) {
            return channels.get(0);
        }
        ChannelDto fallback = new ChannelDto();
        fallback.setId(1L);
        fallback.setName("CUSTOM");
        fallback.setBaseChannelCode("CS");
        return fallback;
    }
}
