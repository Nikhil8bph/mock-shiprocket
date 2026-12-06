package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ShiprocketApiException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.*;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderFacade orderFacade;
    private final ShipmentFacade shipmentFacade;
    private final ChannelFacade channelFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final ProductFacade productFacade;
    private final TrackingFacade trackingFacade;
    private final FileImportFacade fileImportFacade;
    private final ApiMapper apiMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional
    public OrderCreateResponse createCustomOrder(AuthUserPrincipal principal, CreateOrderRequest req) {
        return createOrderInternal(principal, req, false);
    }

    @Transactional
    public OrderCreateResponse createChannelOrder(AuthUserPrincipal principal, CreateOrderRequest req) {
        return createOrderInternal(principal, req, true);
    }

    private OrderCreateResponse createOrderInternal(AuthUserPrincipal principal, CreateOrderRequest req, boolean channelSpecific) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        if (req == null) {
            throw new ValidationApiException("Request body is required", Map.of("request", List.of("Request body cannot be empty.")));
        }

        String channelOrderId = SandboxUtils.safeString(req.getOrderId());
        ShiprocketValidation.requireNonBlank(channelOrderId, "order_id", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingCustomerName(), "billing_customer_name", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingAddress(), "billing_address", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingCity(), "billing_city", errors);
        ShiprocketValidation.requireNonNull(req.getBillingPincode(), "billing_pincode", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingState(), "billing_state", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingCountry(), "billing_country", errors);
        ShiprocketValidation.requireNonBlank(req.getBillingEmail(), "billing_email", errors);
        ShiprocketValidation.requireNonNull(req.getBillingPhone(), "billing_phone", errors);
        ShiprocketValidation.requireNonBlank(req.getPaymentMethod(), "payment_method", errors);
        ShiprocketValidation.requireNonNull(req.getSubTotal(), "sub_total", errors);
        ShiprocketValidation.requireNonEmptyList(req.getOrderItems(), "order_items", errors);
        if (channelSpecific) {
            ShiprocketValidation.requireNonNull(SandboxUtils.parseFlexibleLong(req.getChannelId(), null), "channel_id", errors);
        }

        boolean sameAsBilling = SandboxUtils.parseFlexibleBoolean(req.getShippingIsBilling(), true);
        if (!sameAsBilling) {
            ShiprocketValidation.requireNonBlank(req.getShippingCustomerName(), "shipping_customer_name", errors);
            ShiprocketValidation.requireNonBlank(req.getShippingAddress(), "shipping_address", errors);
            ShiprocketValidation.requireNonBlank(req.getShippingCity(), "shipping_city", errors);
            ShiprocketValidation.requireNonNull(req.getShippingPincode(), "shipping_pincode", errors);
            ShiprocketValidation.requireNonBlank(req.getShippingState(), "shipping_state", errors);
            ShiprocketValidation.requireNonBlank(req.getShippingCountry(), "shipping_country", errors);
            ShiprocketValidation.requireNonNull(req.getShippingPhone(), "shipping_phone", errors);
        }
        ShiprocketValidation.throwIfAny(errors);

        if (orderFacade.existsByCompanyIdAndChannelOrderId(companyId, channelOrderId)) {
            throw new ValidationApiException("Order ID already exists",
                    Map.of("order_id", List.of("Order with order_id '" + channelOrderId + "' already exists.")));
        }

        ChannelDto channel = resolveChannel(companyId, SandboxUtils.parseFlexibleLong(req.getChannelId(), null), channelSpecific);
        PickupLocationDto pickup = resolvePickupLocation(companyId, req.getPickupLocation(),
                SandboxUtils.parseFlexibleLong(req.getPickupLocationId(), null));

        OrderDto orderDto = apiMapper.toOrderDto(req);
        orderDto.setCompanyId(companyId);
        orderDto.setChannelId(channel.getId());
        orderDto.setChannelName(channel.getName());
        orderDto.setBaseChannelCode(channel.getBaseChannelCode());
        if (orderDto.getCompanyName() == null) {
            orderDto.setCompanyName(principal.getCompanyName());
        }
        if (pickup != null) {
            orderDto.setPickupLocation(pickup.getPickupLocation());
            orderDto.setPickupLocationId(pickup.getId());
            orderDto.setPickupPincode(pickup.getPinCode());
        } else if (orderDto.getPickupLocation() == null) {
            orderDto.setPickupLocation("Primary");
            orderDto.setPickupPincode("110002");
        }
        orderDto.setStatus("NEW");
        orderDto.setStatusCode(1);
        orderDto.setSubStatus("");
        orderDto.setMasterStatus("");
        String shipMethod = req.getShippingMethod() != null && !req.getShippingMethod().isBlank()
                ? req.getShippingMethod().trim()
                : (req.getMode() != null && !req.getMode().isBlank() ? req.getMode().trim() : "SR_STANDARD");
        orderDto.setShippingMethod(shipMethod);
        orderDto.setSla("2 days");
        orderDto.setReturnOrder(false);
        orderDto.setIsInternational(0);

        ShipmentDto shipmentDto = buildInitialShipment(companyId, orderDto);
        OrderDto saved = orderFacade.createOrderWithShipment(orderDto, shipmentDto);
        Long shipmentId = saved.getShipments().isEmpty() ? null : saved.getShipments().get(0).getId();

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "ORDER_CREATED",
                String.valueOf(saved.getId()),
                "Order Created #" + saved.getChannelOrderId() + " (SR #" + saved.getId() + ")",
                "Shiprocket Sandbox Order Created\n"
                        + "Order ID: " + saved.getId() + "\n"
                        + "Channel Order ID: " + saved.getChannelOrderId() + "\n"
                        + "Shipment ID: " + shipmentId + "\n"
                        + "Customer: " + saved.getShippingCustomerName() + " (" + saved.getShippingPincode() + ")\n"
                        + "Payment: " + saved.getPaymentMethod() + " | Total: " + saved.getTotal()));

        return OrderCreateResponse.builder()
                .orderId(saved.getId())
                .shipmentId(shipmentId)
                .status(saved.getStatus())
                .statusCode(saved.getStatusCode())
                .onboardingCompletedNow(0)
                .awbCode(null)
                .courierCompanyId(null)
                .courierName(null)
                .companyName(saved.getCompanyName())
                .build();
    }

    @Transactional
    public MessageResponse updatePickupLocation(AuthUserPrincipal principal, UpdatePickupLocationRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> orderIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getOrderId() : null);
        ShiprocketValidation.requireNonEmptyList(orderIds, "order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupLocation() : null, "pickup_location", errors);
        ShiprocketValidation.throwIfAny(errors);

        PickupLocationDto pickup = pickupLocationFacade.findByCompanyIdAndName(companyId, req.getPickupLocation().trim())
                .orElseThrow(() -> new ValidationApiException("Invalid pickup location",
                        Map.of("pickup_location", List.of("Pickup location '" + req.getPickupLocation() + "' does not exist."))));

        List<OrderDto> orders = orderFacade.findByCompanyIdAndIds(companyId, orderIds);
        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("No matching orders found for the provided order_id(s).");
        }

        for (OrderDto order : orders) {
            if ("CANCELED".equalsIgnoreCase(order.getStatus())) {
                throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Cannot update pickup location of a cancelled order: " + order.getId());
            }
            order.setPickupLocation(pickup.getPickupLocation());
            order.setPickupLocationId(pickup.getId());
            order.setPickupPincode(pickup.getPinCode());
            orderFacade.saveOrder(order);
        }

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "PICKUP_LOCATION_UPDATED",
                orderIds.toString(),
                "Pickup Location Updated to " + pickup.getPickupLocation(),
                "Updated pickup location for order(s) " + orderIds + " to '" + pickup.getPickupLocation() + "' (" + pickup.getPinCode() + ")."));

        return MessageResponse.builder()
                .message("Pickup location updated successfully!")
                .build();
    }

    @Transactional
    public MessageResponse updateDeliveryAddress(AuthUserPrincipal principal, UpdateDeliveryAddressRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        Long orderId = SandboxUtils.parseFlexibleLong(req != null ? req.getOrderId() : null, null);
        ShiprocketValidation.requireNonNull(orderId, "order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCustomerName() : null, "shipping_customer_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingAddress() : null, "shipping_address", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCity() : null, "shipping_city", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingState() : null, "shipping_state", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getShippingCountry() : null, "shipping_country", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getShippingPincode() : null, "shipping_pincode", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getShippingPhone() : null, "shipping_phone", errors);
        ShiprocketValidation.throwIfAny(errors);

        OrderDto order = orderFacade.findByCompanyIdAndId(companyId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        order.setShippingIsBilling(false);
        order.setShippingCustomerName(req.getShippingCustomerName().trim());
        if (req.getShippingLastName() != null) {
            order.setShippingLastName(req.getShippingLastName().trim());
        }
        order.setShippingAddress(req.getShippingAddress().trim());
        if (req.getShippingAddress2() != null) {
            order.setShippingAddress2(req.getShippingAddress2().trim());
        }
        order.setShippingCity(req.getShippingCity().trim());
        order.setShippingState(req.getShippingState().trim());
        order.setShippingCountry(req.getShippingCountry().trim());
        order.setShippingPincode(SandboxUtils.safeString(req.getShippingPincode()));
        order.setShippingPhone(SandboxUtils.safeString(req.getShippingPhone()));
        if (req.getShippingEmail() != null) {
            order.setShippingEmail(req.getShippingEmail().trim());
        }
        if (req.getBillingAlternatePhone() != null) {
            order.setBillingAlternatePhone(SandboxUtils.safeString(req.getBillingAlternatePhone()));
        }

        orderFacade.saveOrder(order);

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "DELIVERY_ADDRESS_UPDATED",
                String.valueOf(order.getId()),
                "Delivery Address Updated for Order #" + order.getId(),
                "Updated shipping address for Order #" + order.getId() + " to: "
                        + order.getShippingAddress() + ", " + order.getShippingCity() + " - " + order.getShippingPincode()));

        return MessageResponse.builder()
                .message("Customer delivery address updated successfully.")
                .build();
    }

    @Transactional
    public OrderUpdateResponse updateOrder(AuthUserPrincipal principal, CreateOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String rawOrderId = req != null ? SandboxUtils.safeString(req.getOrderId()) : null;
        ShiprocketValidation.requireNonBlank(rawOrderId, "order_id", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getOrderItems() : null, "order_items", errors);
        ShiprocketValidation.throwIfAny(errors);

        Long numericId = SandboxUtils.parseFlexibleLong(rawOrderId, null);
        Optional<OrderDto> found = numericId != null
                ? orderFacade.findByCompanyIdAndId(companyId, numericId)
                : Optional.empty();
        if (found.isEmpty()) {
            found = orderFacade.findByCompanyIdAndChannelOrderId(companyId, rawOrderId);
        }
        OrderDto order = found.orElseThrow(() -> new ResourceNotFoundException("Order not found: " + rawOrderId));

        ShipmentDto shipment = order.getShipments().isEmpty() ? null : order.getShipments().get(0);
        if (shipment != null && shipment.getAwbCode() != null && !shipment.getAwbCode().isBlank()) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                    "Order cannot be updated once AWB is assigned (Ready to Ship).");
        }

        int oldStatusCode = order.getStatusCode();
        List<OrderItemDto> newItems = req.getOrderItems().stream()
                .map(apiMapper::toOrderItemDto)
                .toList();

        if (req.getSubTotal() != null) {
            BigDecimal subTotal = SandboxUtils.parseFlexibleDecimal(req.getSubTotal(), order.getSubTotal());
            order.setSubTotal(subTotal);
            order.setTotal(subTotal.add(order.getShippingCharges()).add(order.getGiftwrapCharges()).add(order.getTransactionCharges()));
        }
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

        OrderDto saved = orderFacade.replaceOrderItemsAndSave(order, newItems);

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "ORDER_UPDATED",
                String.valueOf(saved.getId()),
                "Order Updated #" + saved.getId(),
                "Updated order #" + saved.getId() + " (" + newItems.size() + " item(s))."));

        return OrderUpdateResponse.builder()
                .success(true)
                .partiallyUpdate(false)
                .notUpdatedFields("")
                .orderId(saved.getId())
                .shipmentId(shipment != null ? shipment.getId() : null)
                .newOrderStatus(saved.getStatus())
                .oldOrderStatus(oldStatusCode)
                .awbCode(shipment != null ? SandboxUtils.nonNullOrEmpty(shipment.getAwbCode()) : "")
                .courierCompanyId(shipment != null && shipment.getCourierCompanyId() != null ? String.valueOf(shipment.getCourierCompanyId()) : "")
                .courierName(shipment != null ? SandboxUtils.nonNullOrEmpty(shipment.getCourierName()) : "")
                .build();
    }

    @Transactional
    public MessageResponse cancelOrders(AuthUserPrincipal principal, CancelOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> ids = req != null ? SandboxUtils.parseFlexibleLongList(req.getIds()) : List.of();
        ShiprocketValidation.requireNonEmptyList(ids, "ids", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<OrderDto> orders = orderFacade.findByCompanyIdAndIds(companyId, ids);
        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("No matching orders found for ids: " + ids);
        }

        for (OrderDto order : orders) {
            order.setStatus("CANCELED");
            order.setStatusCode(5);
            orderFacade.saveOrder(order);

            for (ShipmentDto shipment : order.getShipments()) {
                shipment.setStatus("CANCELED");
                shipment.setStatusCode(5);
                shipmentFacade.saveShipment(shipment);
                if (shipment.getAwbCode() != null && !shipment.getAwbCode().isBlank()) {
                    trackingFacade.recordActivity(shipment.getId(), shipment.getAwbCode(),
                            "5", "5", "CANCELED", "Order cancelled by seller", order.getPickupLocation());
                }
            }
        }

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "ORDER_CANCELED",
                ids.toString(),
                "Order(s) Cancelled: " + ids,
                "Cancelled Shiprocket order(s): " + ids));

        return MessageResponse.builder()
                .message("Order cancelled successfully.")
                .build();
    }

    @Transactional
    public List<FulfillOrderItemResponse> fulfillOrderItems(AuthUserPrincipal principal, FulfillOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getData() : null, "data", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<FulfillOrderItemResponse> results = new ArrayList<>();
        for (FulfillOrderRequest.FulfillItem itemReq : req.getData()) {
            Long orderId = SandboxUtils.parseFlexibleLong(itemReq.getOrderId(), null);
            Long productId = SandboxUtils.parseFlexibleLong(itemReq.getOrderProductId(), null);
            int qty = Math.max(1, SandboxUtils.parseFlexibleInt(itemReq.getQuantity(), 1));
            String action = itemReq.getAction() != null ? itemReq.getAction().trim().toLowerCase() : "add";

            OrderDto order = orderId != null ? orderFacade.findByCompanyIdAndId(companyId, orderId).orElse(null) : null;
            if (order == null) {
                results.add(FulfillOrderItemResponse.builder()
                        .success(false)
                        .message("Order not found: " + itemReq.getOrderId())
                        .data(FulfillOrderItemResponse.FulfillData.builder()
                                .orderId(itemReq.getOrderId())
                                .orderProductId(itemReq.getOrderProductId())
                                .quantity(itemReq.getQuantity())
                                .action(action)
                                .build())
                        .build());
                continue;
            }

            Optional<OrderItemDto> orderItemOpt = productId != null
                    ? orderFacade.findOrderItem(productId, orderId)
                    : order.getItems().stream().findFirst();
            if (orderItemOpt.isPresent()) {
                OrderItemDto item = orderItemOpt.get();
                if ("add".equals(action)) {
                    item.setUnits(item.getUnits() + qty);
                }
                orderFacade.saveOrderItem(orderId, item);

                productFacade.findByCompanyIdAndSku(companyId, item.getSku()).ifPresent(prod -> {
                    prod.setTotalQuantity(prod.getTotalQuantity() + qty);
                    prod.setAvailableQuantity(prod.getAvailableQuantity() + qty);
                    productFacade.save(prod);
                });
            }

            results.add(FulfillOrderItemResponse.builder()
                    .success(true)
                    .message("Inventory added successfully")
                    .data(FulfillOrderItemResponse.FulfillData.builder()
                            .orderId(orderId)
                            .orderProductId(productId)
                            .quantity(qty)
                            .action(action)
                            .build())
                    .build());
        }
        return results;
    }

    @Transactional
    public List<MapOrderProductItemResponse> mapOrderProducts(AuthUserPrincipal principal, MapOrderProductsRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getData() : null, "data", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<MapOrderProductItemResponse> results = new ArrayList<>();
        for (MapOrderProductsRequest.MapItem mapReq : req.getData()) {
            Long orderId = SandboxUtils.parseFlexibleLong(mapReq.getOrderId(), null);
            Long orderProductId = SandboxUtils.parseFlexibleLong(mapReq.getOrderProductId(), null);
            String masterSku = SandboxUtils.safeString(mapReq.getMasterSku());

            Optional<OrderItemDto> itemOpt = (orderId != null && orderProductId != null)
                    ? orderFacade.findOrderItem(orderProductId, orderId)
                    : Optional.empty();
            if (itemOpt.isEmpty() || masterSku == null) {
                results.add(MapOrderProductItemResponse.builder()
                        .statusCode(422)
                        .success(false)
                        .message("Unable to map product; verify order_id, order_product_id and master_sku.")
                        .data(MapOrderProductItemResponse.MapData.builder()
                                .orderId(mapReq.getOrderId())
                                .orderProductId(mapReq.getOrderProductId())
                                .masterSku(masterSku)
                                .build())
                        .build());
                continue;
            }

            OrderItemDto item = itemOpt.get();
            item.setSku(masterSku);
            item.setMapped(true);
            productFacade.findByCompanyIdAndSku(companyId, masterSku)
                    .ifPresent(prod -> item.setProductId(prod.getId()));
            orderFacade.saveOrderItem(orderId, item);

            results.add(MapOrderProductItemResponse.builder()
                    .statusCode(200)
                    .success(true)
                    .message("Product mapped successfully.")
                    .data(MapOrderProductItemResponse.MapData.builder()
                            .orderId(orderId)
                            .orderProductId(orderProductId)
                            .masterSku(masterSku)
                            .build())
                    .build());
        }
        return results;
    }

    @Transactional
    public FileImportIdResponse importOrders(AuthUserPrincipal principal, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationApiException("Oops! Something went wrong.",
                    Map.of("file", List.of("The file field is required.")));
        }
        Long companyId = principal.getCompanyId();
        int importedCount = 0;
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "orders_import.csv";

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                String[] cols = line.split(",");
                if (cols.length >= 2) {
                    String extOrderId = cols[0].trim();
                    if (!extOrderId.isBlank() && !orderFacade.existsByCompanyIdAndChannelOrderId(companyId, extOrderId)) {
                        CreateOrderRequest req = new CreateOrderRequest();
                        req.setOrderId(extOrderId);
                        req.setOrderDate(SandboxUtils.formatSqlNow());
                        req.setPickupLocation("Primary");
                        req.setBillingCustomerName(cols.length > 1 && !cols[1].isBlank() ? cols[1].trim() : "CSV Customer");
                        req.setBillingAddress("Imported CSV Address");
                        req.setBillingCity("New Delhi");
                        req.setBillingPincode("110002");
                        req.setBillingState("Delhi");
                        req.setBillingCountry("India");
                        req.setBillingEmail(sandboxProperties.getMail().getTo());
                        req.setBillingPhone("9999999999");
                        req.setShippingIsBilling(true);
                        req.setPaymentMethod("Prepaid");
                        req.setSubTotal("100");
                        OrderItemRequest item = new OrderItemRequest();
                        item.setName(cols.length > 2 && !cols[2].isBlank() ? cols[2].trim() : "Imported Item");
                        item.setSku("CSV-SKU-" + extOrderId);
                        item.setUnits("1");
                        item.setSellingPrice("100");
                        req.setOrderItems(List.of(item));
                        createOrderInternal(principal, req, false);
                        importedCount++;
                    }
                }
            }
        } catch (Exception ignored) {
            // Keep import fault-tolerant for varied sandbox CSV shapes
        }

        FileImportDto dto = new FileImportDto();
        dto.setCompanyId(companyId);
        dto.setImportType("ORDER_IMPORT");
        dto.setFileName(fileName);
        dto.setStatus("COMPLETED");
        dto.setRecordsTotal(importedCount);
        dto.setRecordsProcessed(importedCount);
        dto.setRecordsFailed(0);
        dto.setMessage("Bulk order import processed successfully (" + importedCount + " order(s)).");
        FileImportDto saved = fileImportFacade.save(dto);

        return FileImportIdResponse.builder().id(saved.getId()).build();
    }

    @Transactional(readOnly = true)
    public OrderListResponse listOrders(
            AuthUserPrincipal principal,
            Integer page,
            Integer perPage,
            String sort,
            String sortBy,
            String to,
            String from,
            String updatedFrom,
            String updatedTo,
            String filterBy,
            String filter,
            String search,
            String pickupLocation,
            Long channelId,
            Integer fbs,
            Integer fbsAllOrders) {
        validateUpdatedRange(updatedFrom, updatedTo);

        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "status".equalsIgnoreCase(sortBy) ? "status" : "id";
        Pageable pageable = PageRequest.of(pageNum - 1, size, Sort.by(direction, sortField));

        Page<OrderDto> result = orderFacade.searchOrders(
                principal.getCompanyId(), false, filterBy, filter, search,
                pickupLocation, channelId, fbs, fbsAllOrders,
                from, to, updatedFrom, updatedTo, pageable);

        List<OrderListResponse.OrderSummary> summaries = result.getContent().stream()
                .map(apiMapper::toOrderSummary)
                .toList();

        return OrderListResponse.builder()
                .data(summaries)
                .meta(buildPagination(result, pageNum, size))
                .build();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetails(AuthUserPrincipal principal, Long orderId) {
        if (orderId == null) {
            throw new ValidationApiException("Order id is required", Map.of("id", List.of("The id parameter is required.")));
        }
        OrderDto order = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), orderId)
                .orElseThrow(() -> new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Order ID not found"));
        return apiMapper.toOrderDetailResponse(order);
    }

    @Transactional
    public ExportOrdersResponse exportOrders(AuthUserPrincipal principal) {
        Long companyId = principal.getCompanyId();
        String downloadUrl = sandboxProperties.getBaseUrl()
                + "/v1/external/sandbox/documents/orders-export/" + companyId;

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "ORDERS_EXPORTED",
                String.valueOf(companyId),
                "Orders CSV Export Ready",
                "Your Shiprocket Sandbox orders CSV export is ready: " + downloadUrl));

        return ExportOrdersResponse.builder()
                .status(200)
                .isBackgroundDownloading(1)
                .downloadUrl(downloadUrl)
                .build();
    }

    private void validateUpdatedRange(String updatedFrom, String updatedTo) {
        if (updatedTo != null && !updatedTo.isBlank() && (updatedFrom == null || updatedFrom.isBlank())) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                    "Please send update_from date along with update_to date");
        }
        if (updatedFrom != null && !updatedFrom.isBlank()) {
            try {
                LocalDate from = LocalDate.parse(updatedFrom.trim().substring(0, 10));
                if (from.isBefore(LocalDate.now().minusDays(30))) {
                    throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                            "Updated_from date should not be less than 30 days from current date");
                }
                if (updatedTo != null && !updatedTo.isBlank()) {
                    LocalDate to = LocalDate.parse(updatedTo.trim().substring(0, 10));
                    if (ChronoUnit.DAYS.between(from, to) > 30) {
                        throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                                "Difference between updated_from and update_to date should not be greater than 30 days.");
                    }
                }
            } catch (ShiprocketApiException ex) {
                throw ex;
            } catch (Exception ignored) {
            }
        }
    }

    private ChannelDto resolveChannel(Long companyId, Long channelId, boolean explicitRequired) {
        if (channelId != null) {
            return channelFacade.findByCompanyIdAndId(companyId, channelId)
                    .orElseThrow(() -> new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Given channel id does not exist"));
        }
        if (explicitRequired) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Given channel id does not exist");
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

    private PickupLocationDto resolvePickupLocation(Long companyId, String name, Long id) {
        if (id != null) {
            Optional<PickupLocationDto> byId = pickupLocationFacade.findByCompanyIdAndId(companyId, id);
            if (byId.isPresent()) {
                return byId.get();
            }
        }
        if (name != null && !name.isBlank()) {
            Optional<PickupLocationDto> byName = pickupLocationFacade.findByCompanyIdAndName(companyId, name.trim());
            if (byName.isPresent()) {
                return byName.get();
            }
        }
        List<PickupLocationDto> all = pickupLocationFacade.findByCompanyId(companyId);
        return all.isEmpty() ? null : all.get(0);
    }

    private ShipmentDto buildInitialShipment(Long companyId, OrderDto orderDto) {
        ShipmentDto s = new ShipmentDto();
        s.setCompanyId(companyId);
        s.setStatus("NEW");
        s.setStatusCode(1);
        s.setWeight(orderDto.getWeightKg());
        s.setLengthCm(orderDto.getLengthCm());
        s.setBreadthCm(orderDto.getBreadthCm());
        s.setHeightCm(orderDto.getHeightCm());
        s.setDimensions(orderDto.getLengthCm() + "x" + orderDto.getBreadthCm() + "x" + orderDto.getHeightCm());
        double vol = (orderDto.getLengthCm() * orderDto.getBreadthCm() * orderDto.getHeightCm()) / 5000.0;
        s.setVolumetricWeight(Math.round(vol * 100.0) / 100.0);
        s.setCourierName("");
        s.setAwbCode("");
        s.setReturnAwbCode("");
        s.setEtd("NA");
        return s;
    }

    public static PaginationMeta buildPagination(Page<?> page, int currentPage, int perPage) {
        return PaginationMeta.of(
                page.getTotalElements(),
                page.getNumberOfElements(),
                perPage,
                currentPage,
                page.getTotalPages(),
                null);
    }
}
