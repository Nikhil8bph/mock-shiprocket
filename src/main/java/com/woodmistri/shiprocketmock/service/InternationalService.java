package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.*;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InternationalService {

    private final InternationalFacade internationalFacade;
    private final OrderFacade orderFacade;
    private final ShipmentFacade shipmentFacade;
    private final ChannelFacade channelFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final CourierFacade courierFacade;
    private final TrackingFacade trackingFacade;
    private final CourierService courierService;
    private final DocumentService documentService;
    private final NdrTrackingService ndrTrackingService;
    private final ApiMapper apiMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional
    public InternationalKycResponse submitKyc(AuthUserPrincipal principal, InternationalKycRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getOrganizationType() : null, "organization_type", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getIpAddress() : null, "ip_address", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getDocuments() : null, "documents", errors);
        ShiprocketValidation.throwIfAny(errors);

        int count = req.getDocuments().stream()
                .mapToInt(g -> g.getAttachment() == null ? 0 : g.getAttachment().size())
                .sum();

        InternationalKycDto dto = new InternationalKycDto();
        dto.setCompanyId(principal.getCompanyId());
        dto.setOrganizationType(req.getOrganizationType().trim());
        dto.setIpAddress(req.getIpAddress().trim());
        dto.setDocumentsCount(count);
        dto.setStatus("APPROVED");
        internationalFacade.saveKyc(dto);

        return InternationalKycResponse.builder()
                .success(true)
                .message("International KYC verified and approved.")
                .build();
    }

    @Transactional
    public AddBankDetailsResponse addBankDetails(AuthUserPrincipal principal, AddBankDetailsRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String accType = req != null ? SandboxUtils.safeString(req.getBankAccountType()) : null;
        String beneficiary = req != null ? SandboxUtils.safeString(req.getBeneficiaryName()) : null;
        String ifsc = req != null ? SandboxUtils.safeString(req.getBankIfscCode()) : null;
        String accNum = req != null ? SandboxUtils.safeString(req.getBankAccountNumber()) : null;
        ShiprocketValidation.requireNonBlank(accType, "bank_account_type", errors);
        ShiprocketValidation.requireNonBlank(beneficiary, "beneficiary_name", errors);
        ShiprocketValidation.requireNonBlank(ifsc, "bank_ifsc_code", errors);
        ShiprocketValidation.requireNonBlank(accNum, "bank_account_number", errors);
        if (accType != null && !"saving".equalsIgnoreCase(accType) && !"current".equalsIgnoreCase(accType)) {
            errors.put("bank_account_type", List.of("Must be either 'saving' or 'current'."));
        }
        if (accNum != null && !accNum.matches("\\d{9,18}")) {
            errors.put("bank_account_number", List.of("Bank account number must be between 9 and 18 digits."));
        }
        ShiprocketValidation.throwIfAny(errors);

        BankDetailDto dto = apiMapper.toBankDetailDto(req);
        dto.setCompanyId(principal.getCompanyId());
        dto.setStatus("VERIFIED");
        internationalFacade.saveBankDetails(dto);

        return AddBankDetailsResponse.builder()
                .success(true)
                .statusCode(200)
                .errors(Collections.emptyList())
                .message("Bank details added successfully.")
                .build();
    }

    @Transactional
    public OrderCreateResponse createInternationalOrder(AuthUserPrincipal principal, CreateOrderRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String channelOrderId = req != null ? SandboxUtils.safeString(req.getOrderId()) : null;
        ShiprocketValidation.requireNonBlank(channelOrderId, "order_id", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBillingCustomerName() : null, "billing_customer_name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getBillingCountry() : null, "billing_country", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getSubTotal() : null, "sub_total", errors);
        ShiprocketValidation.requireNonEmptyList(req != null ? req.getOrderItems() : null, "order_items", errors);
        boolean sameAsBilling = req == null || SandboxUtils.parseFlexibleBoolean(req.getShippingIsBilling(), true);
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

        Long requestedChannelId = SandboxUtils.parseFlexibleLong(req.getChannelId(), null);
        ChannelDto channel;
        if (requestedChannelId != null) {
            channel = channelFacade.findByCompanyIdAndId(companyId, requestedChannelId)
                    .orElseThrow(() -> new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                            org.springframework.http.HttpStatus.BAD_REQUEST, "Given channel id does not exist"));
        } else {
            channel = channelFacade.findByCompanyId(companyId).stream().findFirst().orElseGet(() -> {
                ChannelDto c = new ChannelDto();
                c.setId(1L);
                c.setName("CUSTOM");
                c.setBaseChannelCode("CS");
                return c;
            });
        }
        PickupLocationDto pickup = pickupLocationFacade.findByCompanyIdAndName(companyId, req.getPickupLocation())
                .or(() -> pickupLocationFacade.findByCompanyId(companyId).stream().findFirst())
                .orElse(null);

        OrderDto dto = apiMapper.toOrderDto(req);
        dto.setCompanyId(companyId);
        dto.setChannelId(channel.getId());
        dto.setChannelName(channel.getName());
        dto.setBaseChannelCode(channel.getBaseChannelCode());
        if (dto.getCompanyName() == null) {
            dto.setCompanyName(principal.getCompanyName());
        }
        if (pickup != null) {
            dto.setPickupLocation(pickup.getPickupLocation());
            dto.setPickupLocationId(pickup.getId());
            dto.setPickupPincode(pickup.getPinCode());
        }
        dto.setIsInternational(1);
        dto.setCurrency(req.getCurrency() != null && !req.getCurrency().isBlank() ? req.getCurrency().trim() : "USD");
        dto.setStatus("NEW");
        dto.setStatusCode(1);
        dto.setPaymentMethod(req.getPaymentMethod() != null && !req.getPaymentMethod().isBlank()
                ? req.getPaymentMethod().trim() : "Prepaid");

        ShipmentDto ship = new ShipmentDto();
        ship.setCompanyId(companyId);
        ship.setStatus("NEW");
        ship.setStatusCode(1);
        ship.setWeight(dto.getWeightKg());
        ship.setLengthCm(dto.getLengthCm());
        ship.setBreadthCm(dto.getBreadthCm());
        ship.setHeightCm(dto.getHeightCm());
        ship.setDimensions(dto.getLengthCm() + "x" + dto.getBreadthCm() + "x" + dto.getHeightCm());
        ship.setVolumetricWeight(Math.round(((dto.getLengthCm() * dto.getBreadthCm() * dto.getHeightCm()) / 5000.0) * 100.0) / 100.0);
        ship.setEtd("NA");

        OrderDto saved = orderFacade.createOrderWithShipment(dto, ship);
        Long shipmentId = saved.getShipments().isEmpty() ? null : saved.getShipments().get(0).getId();

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "INTERNATIONAL_ORDER_CREATED",
                String.valueOf(saved.getId()),
                "International Order Created #" + saved.getChannelOrderId(),
                "International order #" + saved.getId() + " (" + saved.getCurrency() + " " + saved.getTotal()
                        + ") to " + saved.getShippingCountry()));

        return OrderCreateResponse.builder()
                .orderId(saved.getId())
                .shipmentId(shipmentId)
                .status(saved.getStatus())
                .statusCode(saved.getStatusCode())
                .onboardingCompletedNow(0)
                .companyName(saved.getCompanyName())
                .build();
    }

    @Transactional
    public OrderUpdateResponse updateInternationalOrder(AuthUserPrincipal principal, CreateOrderRequest req) {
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
        OrderDto order = found.orElseThrow(() -> new ResourceNotFoundException("International order not found: " + rawOrderId));

        int oldStatusCode = order.getStatusCode();
        List<OrderItemDto> newItems = req.getOrderItems().stream().map(apiMapper::toOrderItemDto).toList();
        if (req.getCurrency() != null && !req.getCurrency().isBlank()) {
            order.setCurrency(req.getCurrency().trim());
        }
        OrderDto saved = orderFacade.replaceOrderItemsAndSave(order, newItems);
        ShipmentDto shipment = saved.getShipments().isEmpty() ? null : saved.getShipments().get(0);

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
    public InternationalWrapperResponse internationalWrapper(AuthUserPrincipal principal, CreateOrderRequest req) {
        OrderCreateResponse orderRes = createInternationalOrder(principal, req);

        AssignAwbRequest awbReq = new AssignAwbRequest();
        awbReq.setShipmentId(orderRes.getShipmentId());
        awbReq.setCourierId(req.getCourierId());
        AssignAwbResponse awbRes = courierService.assignAwb(principal, awbReq, true);
        AssignAwbResponse.AwbData awb = awbRes.getResponse().getData();

        PickupRequest pickupReq = new PickupRequest();
        pickupReq.setShipmentId(List.of(orderRes.getShipmentId()));
        PickupGenerateResponse pickupRes = courierService.generatePickup(principal, pickupReq);

        GenerateManifestRequest manReq = new GenerateManifestRequest();
        manReq.setShipmentId(List.of(orderRes.getShipmentId()));
        GenerateManifestResponse manRes = documentService.generateManifest(principal, manReq);

        GenerateLabelRequest lblReq = new GenerateLabelRequest();
        lblReq.setShipmentId(List.of(orderRes.getShipmentId()));
        GenerateLabelResponse lblRes = documentService.generateLabel(principal, lblReq);

        return InternationalWrapperResponse.builder()
                .pickupLocationAdded(0)
                .orderCreated(1)
                .awbGenerated(1)
                .labelGenerated(lblRes.getLabelCreated())
                .pickupGenerated(1)
                .manifestGenerated(manRes.getStatus() != null && manRes.getStatus() == 1 ? 1 : 0)
                .pickupScheduledDate(pickupRes.getResponse().getPickupScheduledDate())
                .pickupBookedDate(SandboxUtils.formatSqlNow())
                .orderId(orderRes.getOrderId())
                .shipmentId(orderRes.getShipmentId())
                .awbCode(awb.getAwbCode())
                .courierCompanyId(awb.getCourierCompanyId())
                .courierName(awb.getCourierName())
                .assignedDateTime(awb.getAssignedDateTime().getDate())
                .appliedWeight(awb.getAppliedWeight())
                .cod(0)
                .labelUrl(lblRes.getLabelUrl())
                .manifestUrl(manRes.getManifestUrl())
                .routingCode(awb.getRoutingCode())
                .rtoRoutingCode(awb.getRtoRoutingCode())
                .pickupTokenNumber(pickupRes.getResponse().getPickupTokenNumber())
                .build();
    }

    @Transactional(readOnly = true)
    public ServiceabilityResponse internationalServiceability(
            AuthUserPrincipal principal, Double weight, Integer cod, String deliveryCountry, Long orderId, String pickupPostcode) {
        if (orderId != null) {
            OrderDto order = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order does not exist!"));
            if (weight == null) {
                weight = order.getWeightKg();
            }
            if (deliveryCountry == null || deliveryCountry.isBlank()) {
                deliveryCountry = order.getShippingCountry();
            }
        } else {
            Map<String, List<String>> errors = ShiprocketValidation.newErrors();
            ShiprocketValidation.requireNonNull(weight, "weight", errors);
            ShiprocketValidation.requireNonBlank(deliveryCountry, "delivery_country", errors);
            if (cod != null && cod != 0) {
                errors.put("cod", List.of("COD must be 0 for international orders."));
            }
            ShiprocketValidation.throwIfAny(errors);
        }

        if (cod != null && cod != 0) {
            throw new ValidationApiException("COD must be 0 for international orders.",
                    Map.of("cod", List.of("COD must be 0 for international orders.")));
        }

        double effWeight = weight != null && weight > 0 ? weight : 1.0;
        String etdDate = SandboxUtils.nowIst().plusDays(7).format(SandboxUtils.DISPLAY_DATE);
        String targetCountry = deliveryCountry != null ? deliveryCountry : "US";
        List<ServiceabilityResponse.AvailableCourierCompany> available = courierFacade.findActiveCouriers().stream()
                .filter(CourierDto::isInternational)
                .map(c -> {
                    BigDecimal baseFreight = c.getBaseFreightCharge() != null ? c.getBaseFreightCharge() : new BigDecimal("500.00");
                    BigDecimal rate = baseFreight
                            .add(BigDecimal.valueOf(effWeight * 250.0))
                            .setScale(2, RoundingMode.HALF_UP);
                    return ServiceabilityResponse.AvailableCourierCompany.builder()
                            .id(c.getId())
                            .courierCompanyId(c.getId())
                            .courierName(c.getName())
                            .baseCourierId(c.getBaseCourierId())
                            .blocked(0)
                            .callBeforeDelivery(c.getCallBeforeDelivery())
                            .chargeWeight(Math.max(effWeight, c.getMinWeight()))
                            .city(targetCountry)
                            .cod(0)
                            .codCharges(BigDecimal.ZERO)
                            .codMultiplier(0.0)
                            .courierType("1")
                            .deliveryBoyContact("Not Available")
                            .deliveryPerformance(4.8)
                            .description("International Air Express")
                            .estimatedDeliveryDays("7")
                            .etd(etdDate)
                            .etdHours(168)
                            .freightCharge(rate)
                            .isHyperlocal(false)
                            .isInternational(1)
                            .isSurface(false)
                            .minWeight(c.getMinWeight())
                            .mode(c.getMode())
                            .pickupAvailability("1")
                            .pickupPerformance(4.9)
                            .podAvailable(c.getPodAvailable())
                            .realtimeTracking(c.getRealtimeTracking())
                            .rating(4.8)
                            .rtoCharges(rate)
                            .rate(rate)
                            .rateDetails(Map.of("freight_charge", rate, "cod_charges", BigDecimal.ZERO))
                            .build();
                })
                .toList();

        Long recId = available.isEmpty() ? null : available.get(0).getCourierCompanyId();
        return ServiceabilityResponse.builder()
                .companyAutoShipmentInsuranceSetting(false)
                .covidZones(Collections.emptyMap())
                .currency("INR")
                .status(200)
                .data(ServiceabilityResponse.ServiceabilityData.builder()
                        .isRecommendationEnabled(1)
                        .recommendedBy(Map.of("id", 6, "title", "Shiprocket International Recommends"))
                        .recommendedCourierCompanyId(recId)
                        .shiprocketRecommendedCourierId(recId)
                        .availableCourierCompanies(available)
                        .build())
                .build();
    }

    @Transactional
    public AssignAwbResponse assignInternationalAwb(AuthUserPrincipal principal, AssignAwbRequest req) {
        return courierService.assignAwb(principal, req, true);
    }

    @Transactional
    public GenerateManifestResponse generateInternationalManifest(AuthUserPrincipal principal, GenerateManifestRequest req) {
        return documentService.generateManifest(principal, req);
    }

    @Transactional(readOnly = true)
    public InternationalTrackingResponse trackInternationalOrders(AuthUserPrincipal principal) {
        Long companyId = principal.getCompanyId();
        List<OrderDto> intlOrders = orderFacade.findInternationalOrders(companyId);
        List<InternationalTrackingResponse.InternationalTrackItem> items = intlOrders.stream()
                .map(o -> {
                    PickupLocationDto pickup = pickupLocationFacade.findByCompanyIdAndName(companyId, o.getPickupLocation())
                            .or(() -> pickupLocationFacade.findByCompanyId(companyId).stream().findFirst())
                            .orElse(null);

                    List<OrderListResponse.OrderProductSummary> products = o.getItems().stream()
                            .map(i -> OrderListResponse.OrderProductSummary.builder()
                                    .id(i.getId())
                                    .channelOrderProductId(i.getChannelOrderProductId() != null ? i.getChannelOrderProductId() : String.valueOf(i.getId()))
                                    .name(i.getName())
                                    .channelSku(i.getChannelSku() != null ? i.getChannelSku() : i.getSku())
                                    .sku(i.getSku())
                                    .quantity(i.getUnits())
                                    .productId(i.getProductId())
                                    .available(i.getUnits())
                                    .status(i.getStatus())
                                    .hsn(SandboxUtils.nonNullOrEmpty(i.getHsn()))
                                    .build())
                            .toList();

                    List<InternationalTrackingResponse.InternationalShipmentItem> ships = o.getShipments().stream()
                            .map(s -> InternationalTrackingResponse.InternationalShipmentItem.builder()
                                    .id(s.getId())
                                    .isdCode(SandboxUtils.nonNullOrEmpty(o.getShippingIsdCode()))
                                    .courier(SandboxUtils.nonNullOrEmpty(s.getCourierName()))
                                    .courierId(s.getCourierCompanyId())
                                    .shippingCharges("")
                                    .weight(String.format("%.2f", s.getWeight()))
                                    .dimensions(s.getDimensions())
                                    .shippedDate(SandboxUtils.formatSql(s.getShippedDate()))
                                    .pickupScheduledDate(SandboxUtils.nonNullOrEmpty(s.getPickupScheduledDate()))
                                    .pickupTokenNumber(s.getPickupTokenNumber())
                                    .awb(SandboxUtils.nonNullOrEmpty(s.getAwbCode()))
                                    .returnAwb(SandboxUtils.nonNullOrEmpty(s.getReturnAwbCode()))
                                    .volumetricWeight(s.getVolumetricWeight())
                                    .pod(s.getPod())
                                    .etd(s.getEtd() != null ? s.getEtd() : "NA")
                                    .saralEtd("NA")
                                    .rtoDeliveredDate("0000-00-00 00:00:00")
                                    .deliveredDate(SandboxUtils.formatSql(s.getDeliveredDate()))
                                    .etdEscalationBtn(false)
                                    .rtoInitiatedDate("0000-00-00 00:00:00")
                                    .packageImages("")
                                    .status(s.getStatusCode())
                                    .pickupId("")
                                    .deliveryExecutiveName("")
                                    .deliveryExecutiveNumber("")
                                    .build())
                            .toList();

                    ShipmentDto primary = o.getShipments().isEmpty() ? null : o.getShipments().get(0);
                    List<String> activities = primary != null
                            ? trackingFacade.findByShipmentId(primary.getId()).stream().map(TrackingActivityDto::getSrStatusLabel).toList()
                            : List.of("ORDER_CREATED");

                    Map<String, Object> pickupDetail = new LinkedHashMap<>();
                    if (pickup != null) {
                        pickupDetail.put("id", pickup.getId());
                        pickupDetail.put("pickup_code", pickup.getPickupCode());
                        pickupDetail.put("address", pickup.getAddress());
                        pickupDetail.put("city", pickup.getCity());
                        pickupDetail.put("state", pickup.getState());
                        pickupDetail.put("country", pickup.getCountry());
                        pickupDetail.put("pin_code", pickup.getPinCode());
                        pickupDetail.put("email", pickup.getEmail());
                        pickupDetail.put("phone", pickup.getPhone());
                        pickupDetail.put("name", pickup.getName());
                        pickupDetail.put("company_id", pickup.getCompanyId());
                    }

                    return InternationalTrackingResponse.InternationalTrackItem.builder()
                            .id(o.getId())
                            .channelId(o.getChannelId())
                            .channelName(o.getChannelName())
                            .baseChannelCode(o.getBaseChannelCode())
                            .channelOrderId(o.getChannelOrderId())
                            .customerName(SandboxUtils.nonNullOrEmpty(o.getShippingCustomerName()))
                            .customerEmail(SandboxUtils.nonNullOrEmpty(o.getShippingEmail()))
                            .customerPhone(SandboxUtils.nonNullOrEmpty(o.getShippingPhone()))
                            .customerAddress(SandboxUtils.nonNullOrEmpty(o.getShippingAddress()))
                            .customerAddress2(SandboxUtils.nonNullOrEmpty(o.getShippingAddress2()))
                            .customerCity(SandboxUtils.nonNullOrEmpty(o.getShippingCity()))
                            .customerState(SandboxUtils.nonNullOrEmpty(o.getShippingState()))
                            .customerPincode(SandboxUtils.nonNullOrEmpty(o.getShippingPincode()))
                            .customerCountry(SandboxUtils.nonNullOrEmpty(o.getShippingCountry()))
                            .customerAlternatePhone(SandboxUtils.nonNullOrEmpty(o.getBillingAlternatePhone()))
                            .pickupLocation(SandboxUtils.nonNullOrEmpty(o.getPickupLocation()))
                            .orderType(0)
                            .paymentStatus("")
                            .total(o.getTotal().setScale(2, RoundingMode.HALF_UP).toPlainString())
                            .tax(o.getTax().setScale(2, RoundingMode.HALF_UP).toPlainString())
                            .sla(o.getSla())
                            .shippingMethod(o.getShippingMethod())
                            .expedited(0)
                            .status(o.getStatus())
                            .statusCode(o.getStatusCode())
                            .masterStatus(SandboxUtils.nonNullOrEmpty(o.getMasterStatus()))
                            .paymentMethod(o.getPaymentMethod().toLowerCase())
                            .changePaymentMode(false)
                            .isInternational(1)
                            .purposeOfShipment(0)
                            .channelCreatedAt(SandboxUtils.formatDisplay(o.getCreatedAt()))
                            .createdAt(SandboxUtils.formatDisplay(o.getCreatedAt()))
                            .updatedAt(SandboxUtils.formatDisplay(o.getUpdatedAt()))
                            .pickupBoyName("")
                            .pickupBoyContactNo("")
                            .products(products)
                            .shipments(ships)
                            .cod("cod".equalsIgnoreCase(o.getPaymentMethod()) ? 1 : 0)
                            .activities(activities)
                            .allowReturn(0)
                            .isIncomplete(0)
                            .errors(Collections.emptyList())
                            .pickupExceptionReason("")
                            .rtoPrediction("")
                            .showEscalationBtn(0)
                            .escalationStatus("")
                            .piiRemoved(0)
                            .allowMultiship(true)
                            .others(Map.of("weight", o.getWeightKg(), "currency_code", o.getCurrency()))
                            .packageList(Map.of("packages", Collections.emptyList(), "selected", false, "select_item", false, "all_packages", Collections.emptyList()))
                            .pickupAddressDetail(pickupDetail)
                            .rtoAddress(Collections.emptyList())
                            .reEscalate(0)
                            .sellerRequest(Map.of("show_pod_actions", false, "can_request_pod", false, "pod_requested", false, "can_raise_dispute", false))
                            .engage("NA")
                            .orderTag(Collections.emptyList())
                            .isReturn(0)
                            .isB2b(false)
                            .isInsuranceOpt(false)
                            .manifestId("")
                            .manifestGenerated(primary != null && primary.isManifestGenerated())
                            .awbData(Map.of("charges", Map.of(
                                    "freight_charges", primary != null && primary.getFreightCharge() != null ? primary.getFreightCharge().toPlainString() : "0.00",
                                    "applied_weight", String.format("%.3f", o.getWeightKg()))))
                            .escalationHistory(Collections.emptyList())
                            .build();
                })
                .toList();

        return InternationalTrackingResponse.builder()
                .data(items)
                .meta(InternationalTrackingResponse.Meta.builder()
                        .counts(Map.of("total", items.size()))
                        .pagination(PaginationMeta.of(items.size(), items.size(), Math.max(1, items.size()), 1, 1, null))
                        .build())
                .build();
    }
}
