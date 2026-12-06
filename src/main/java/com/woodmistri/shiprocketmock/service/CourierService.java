package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.AssignAwbRequest;
import com.woodmistri.shiprocketmock.dtos.request.BlockedPincodeUploadRequest;
import com.woodmistri.shiprocketmock.dtos.request.PickupRequest;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CourierService {

    private final CourierFacade courierFacade;
    private final ShipmentFacade shipmentFacade;
    private final OrderFacade orderFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final AccountFacade accountFacade;
    private final TrackingFacade trackingFacade;
    private final ApiMapper apiMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional(readOnly = true)
    public CourierListResponse listCouriers(String type) {
        List<CourierDto> all = courierFacade.findAllCouriers();
        List<CourierDto> filtered = all.stream()
                .filter(c -> {
                    if ("active".equalsIgnoreCase(type)) {
                        return c.getStatus() == 1;
                    }
                    if ("inactive".equalsIgnoreCase(type)) {
                        return c.getStatus() != 1;
                    }
                    return true;
                })
                .toList();

        List<CourierListResponse.CourierItem> items = filtered.stream()
                .map(apiMapper::toCourierItem)
                .toList();

        return CourierListResponse.builder()
                .totalCourierCount(all.size())
                .serviceablePincodesCount(29000)
                .pickupPincodesCount(24000)
                .totalRtoCount(0)
                .totalOdaCount(0)
                .courierCount(items.size())
                .courierData(items)
                .build();
    }

    @Transactional(readOnly = true)
    public Object checkServiceability(
            AuthUserPrincipal principal,
            String pickupPostcode,
            String deliveryPostcode,
            Long orderId,
            Integer cod,
            Double weight,
            Double length,
            Double breadth,
            Double height,
            BigDecimal declaredValue,
            String mode,
            Integer isReturn,
            Integer couriersType,
            Integer onlyLocal,
            Integer qcCheck,
            Integer isNewHyperlocal,
            String latFrom,
            String longFrom,
            String latTo,
            String longTo) {
        Long companyId = principal.getCompanyId();
        boolean hyperlocalCoords = latFrom != null && !latFrom.isBlank()
                && longFrom != null && !longFrom.isBlank()
                && latTo != null && !latTo.isBlank()
                && longTo != null && !longTo.isBlank();

        if (orderId != null) {
            Optional<OrderDto> orderOpt = orderFacade.findByCompanyIdAndId(companyId, orderId);
            if (orderOpt.isEmpty()) {
                return Map.of("status", 404, "message", "Order does not exist!");
            }
            OrderDto order = orderOpt.get();
            if (pickupPostcode == null || pickupPostcode.isBlank()) {
                pickupPostcode = order.getPickupPincode();
            }
            if (deliveryPostcode == null || deliveryPostcode.isBlank()) {
                deliveryPostcode = order.getShippingPincode();
            }
            if (cod == null) {
                cod = "cod".equalsIgnoreCase(order.getPaymentMethod()) ? 1 : 0;
            }
            if (weight == null) {
                weight = order.getWeightKg();
            }
        } else if (!(isNewHyperlocal != null && isNewHyperlocal == 1 && hyperlocalCoords)) {
            Map<String, List<String>> errors = ShiprocketValidation.newErrors();
            if (!hyperlocalCoords) {
                ShiprocketValidation.requireNonBlank(pickupPostcode, "pickup_postcode", errors);
                ShiprocketValidation.requireNonBlank(deliveryPostcode, "delivery_postcode", errors);
            }
            if (cod == null) {
                errors.put("cod", List.of("The cod field is required when order id is not present."));
            }
            if (weight == null) {
                errors.put("weight", List.of("The weight field is required when order id is not present."));
            }
            if (!errors.isEmpty()) {
                if ((pickupPostcode == null || pickupPostcode.isBlank())
                        || (deliveryPostcode == null || deliveryPostcode.isBlank())
                        || cod == null || weight == null) {
                    errors.put("order_id", List.of("The order id field is required when pickup postcode / delivery postcode / cod / weight is not present."));
                }
                throw new ValidationApiException("Required field missing", errors);
            }
        }

        boolean isBlocked = courierFacade.isPincodeBlocked(companyId, deliveryPostcode);
        double effWeight = weight != null && weight > 0 ? weight : 0.5;
        boolean isCod = cod != null && cod == 1;

        List<CourierDto> candidates = courierFacade.findActiveCouriers().stream()
                .filter(c -> !c.isInternational())
                .filter(c -> onlyLocal == null || onlyLocal != 1 || c.isHyperlocal())
                .filter(c -> isNewHyperlocal == null || isNewHyperlocal != 1 || c.isHyperlocal())
                .filter(c -> couriersType == null || couriersType != 1 || c.isDocument())
                .filter(c -> qcCheck == null || qcCheck != 1 || (isReturn != null && isReturn == 1 && c.isQcEnabled()))
                .filter(c -> mode == null || mode.isBlank()
                        || ("Air".equalsIgnoreCase(mode) && c.getMode() == 1)
                        || ("Surface".equalsIgnoreCase(mode) && c.getMode() == 0))
                .toList();

        if (isBlocked) {
            candidates = Collections.emptyList();
        }

        if (isNewHyperlocal != null && isNewHyperlocal == 1) {
            List<HyperlocalServiceabilityResponse.HyperlocalCourierRate> hyperlocalRates = candidates.stream()
                    .map(c -> {
                        BigDecimal baseFreight = c.getBaseFreightCharge() != null ? c.getBaseFreightCharge() : new BigDecimal("50.00");
                        BigDecimal rate = baseFreight
                                .add(BigDecimal.valueOf(Math.max(0.0, effWeight - c.getMinWeight()))
                                        .multiply(BigDecimal.valueOf(35.0)))
                                .setScale(2, RoundingMode.HALF_UP);
                        return HyperlocalServiceabilityResponse.HyperlocalCourierRate.builder()
                                .courierName(c.getName())
                                .rates(rate.toPlainString())
                                .build();
                    })
                    .toList();
            return HyperlocalServiceabilityResponse.builder()
                    .status(true)
                    .data(hyperlocalRates)
                    .build();
        }

        List<ServiceabilityResponse.AvailableCourierCompany> available = new ArrayList<>();
        String etdDate = SandboxUtils.nowIst().plusDays(3).format(SandboxUtils.DISPLAY_DATE);
        for (CourierDto c : candidates) {
            BigDecimal baseFreight = c.getBaseFreightCharge() != null ? c.getBaseFreightCharge() : new BigDecimal("50.00");
            BigDecimal freight = baseFreight
                    .add(BigDecimal.valueOf(Math.max(0.0, effWeight - c.getMinWeight()))
                            .multiply(BigDecimal.valueOf(35.0)))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal codFee = isCod ? new BigDecimal("30.00") : BigDecimal.ZERO;
            BigDecimal totalRate = freight.add(codFee).setScale(2, RoundingMode.HALF_UP);

            available.add(ServiceabilityResponse.AvailableCourierCompany.builder()
                    .id(c.getId())
                    .courierCompanyId(c.getId())
                    .courierName(c.getName())
                    .baseCourierId(c.getBaseCourierId())
                    .blocked(0)
                    .callBeforeDelivery(c.getCallBeforeDelivery())
                    .chargeWeight(Math.max(effWeight, c.getMinWeight()))
                    .city("Delhi NCR")
                    .cod(isCod ? 1 : 0)
                    .codCharges(codFee)
                    .codMultiplier(0.02)
                    .courierType(c.getCourierType() == 1 ? "1" : "0")
                    .deliveryBoyContact("Not Available")
                    .deliveryPerformance(4.5)
                    .description("Estimated delivery within 2-4 days")
                    .estimatedDeliveryDays(c.getMode() == 1 ? "2" : "4")
                    .etd(etdDate)
                    .etdHours(c.getMode() == 1 ? 48 : 96)
                    .freightCharge(freight)
                    .isHyperlocal(c.isHyperlocal())
                    .isInternational(0)
                    .isSurface(c.getMode() == 0)
                    .minWeight(c.getMinWeight())
                    .mode(c.getMode())
                    .pickupAvailability("1")
                    .pickupPerformance(4.7)
                    .podAvailable(c.getPodAvailable())
                    .realtimeTracking(c.getRealtimeTracking())
                    .rating(4.6)
                    .rtoCharges(freight)
                    .rate(totalRate)
                    .rateDetails(Map.of("freight_charge", freight, "cod_charges", codFee))
                    .build());
        }

        Long recId = available.isEmpty() ? null : available.get(0).getCourierCompanyId();
        return ServiceabilityResponse.builder()
                .companyAutoShipmentInsuranceSetting(false)
                .covidZones(Collections.emptyMap())
                .currency("INR")
                .status(200)
                .data(ServiceabilityResponse.ServiceabilityData.builder()
                        .isRecommendationEnabled(1)
                        .recommendedBy(Map.of("id", 6, "title", "Shiprocket Recommends"))
                        .recommendedCourierCompanyId(recId)
                        .shiprocketRecommendedCourierId(recId)
                        .availableCourierCompanies(available)
                        .build())
                .build();
    }

    @Transactional
    public AssignAwbResponse assignAwb(AuthUserPrincipal principal, AssignAwbRequest req, boolean international) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        Long shipmentId = SandboxUtils.parseFlexibleLong(req != null ? req.getShipmentId() : null, null);
        ShiprocketValidation.requireNonNull(shipmentId, "shipment_id", errors);
        ShiprocketValidation.throwIfAny(errors);

        ShipmentDto shipment = shipmentFacade.findByCompanyIdAndId(companyId, shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));
        OrderDto order = orderFacade.findByCompanyIdAndId(companyId, shipment.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for shipment: " + shipmentId));

        if ("CANCELED".equalsIgnoreCase(shipment.getStatus())) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Cannot assign AWB to a cancelled shipment.");
        }

        boolean reassign = "reassign".equalsIgnoreCase(req.getStatus());
        if (shipment.getAwbCode() != null && !shipment.getAwbCode().isBlank() && !reassign) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                    "AWB is already assigned to this shipment. Pass status='reassign' to change courier.");
        }

        Long requestedCourierId = SandboxUtils.parseFlexibleLong(req.getCourierId(), null);
        CourierDto courier = selectCourier(requestedCourierId, international);
        boolean isReturn = SandboxUtils.parseFlexibleBoolean(req.getIsReturn(), false) || order.isReturnOrder();

        String awbCode = SandboxUtils.generateNumericAwb();
        java.time.LocalDateTime nowIst = SandboxUtils.nowIst();
        BigDecimal freightCharge = courier.getBaseFreightCharge() != null ? courier.getBaseFreightCharge() : new BigDecimal("50.00");
        shipment.setCourierCompanyId(courier.getId());
        shipment.setCourierName(courier.getName());
        shipment.setAwbCode(awbCode);
        if (isReturn) {
            shipment.setReturnAwbCode(awbCode);
        }
        shipment.setAwbAssignedDate(nowIst);
        shipment.setStatus(isReturn ? "RETURN AWB ASSIGNED" : "READY TO SHIP");
        shipment.setStatusCode(isReturn ? 22 : 2);
        shipment.setRoutingCode("DEL/GGN/" + courier.getId());
        shipment.setRtoRoutingCode("DEL/RTO/" + courier.getId());
        shipment.setFreightCharge(freightCharge.setScale(2, RoundingMode.HALF_UP));
        shipment.setEtd(nowIst.plusDays(3).format(SandboxUtils.DISPLAY_DATE));
        shipmentFacade.saveShipment(shipment);

        order.setStatus(shipment.getStatus());
        order.setStatusCode(shipment.getStatusCode());
        orderFacade.saveOrder(order);

        accountFacade.debitWalletAndRecordStatement(
                companyId,
                freightCharge,
                String.valueOf(order.getId()),
                order.getChannelOrderId(),
                awbCode,
                String.valueOf(shipment.getWeight()),
                "AWB_CHARGE",
                "Freight charge for AWB " + awbCode + " via " + courier.getName());

        trackingFacade.recordActivity(
                shipment.getId(),
                awbCode,
                String.valueOf(shipment.getStatusCode()),
                "2",
                "AWB ASSIGNED",
                "AWB assigned to " + courier.getName(),
                order.getPickupLocation());

        PickupLocationDto pickup = pickupLocationFacade.findByCompanyIdAndName(companyId, order.getPickupLocation())
                .or(() -> pickupLocationFacade.findByCompanyId(companyId).stream().findFirst())
                .orElse(null);

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "AWB_ASSIGNED",
                awbCode,
                "AWB Assigned: " + awbCode + " (" + courier.getName() + ")",
                "Shipment #" + shipment.getId() + " for Order #" + order.getId()
                        + " assigned AWB " + awbCode + " via " + courier.getName() + ". Freight debited: INR " + freightCharge));

        return AssignAwbResponse.builder()
                .awbAssignStatus(1)
                .response(AssignAwbResponse.ResponseWrapper.builder()
                        .data(AssignAwbResponse.AwbData.builder()
                                .courierCompanyId(courier.getId())
                                .awbCode(awbCode)
                                .cod("cod".equalsIgnoreCase(order.getPaymentMethod()) ? 1 : 0)
                                .orderId(order.getId())
                                .shipmentId(shipment.getId())
                                .awbCodeStatus(1)
                                .assignedDateTime(AssignedDateTime.from(nowIst))
                                .appliedWeight(order.getWeightKg())
                                .companyId(companyId)
                                .courierName(courier.getName())
                                .childCourierName(courier.getMasterCompany())
                                .routingCode(shipment.getRoutingCode())
                                .rtoRoutingCode(shipment.getRtoRoutingCode())
                                .invoiceNo(order.getInvoiceNumber() != null ? order.getInvoiceNumber() : "INV-" + order.getId())
                                .transporterId("TRN-" + courier.getId())
                                .transporterName(courier.getMasterCompany())
                                .shippedBy(buildShippedBy(order, pickup))
                                .build())
                        .build())
                .build();
    }

    @Transactional
    public PickupGenerateResponse generatePickup(AuthUserPrincipal principal, PickupRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> shipmentIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getShipmentId() : null);
        ShiprocketValidation.requireNonEmptyList(shipmentIds, "shipment_id", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (shipmentIds.size() > 1) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Only one shipment_id can be passed at a time.");
        }

        Long shipmentId = shipmentIds.get(0);
        ShipmentDto shipment = shipmentFacade.findByCompanyIdAndId(companyId, shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));

        if (shipment.getAwbCode() == null || shipment.getAwbCode().isBlank()) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "AWB must be assigned before requesting pickup.");
        }

        String scheduledDate = resolvePickupDate(SandboxUtils.parseFlexibleStringList(req.getPickupDate()));
        String tokenNo = SandboxUtils.generatePickupToken(companyId, shipmentId);
        java.time.LocalDateTime nowIst = SandboxUtils.nowIst();

        shipment.setPickupScheduledDate(scheduledDate);
        shipment.setPickupGenerated(true);
        shipment.setPickupTokenNumber(tokenNo);
        shipment.setStatus("PICKUP SCHEDULED");
        shipment.setStatusCode(3);
        shipmentFacade.saveShipment(shipment);

        orderFacade.findByCompanyIdAndId(companyId, shipment.getOrderId()).ifPresent(o -> {
            o.setStatus("PICKUP SCHEDULED");
            o.setStatusCode(3);
            orderFacade.saveOrder(o);
        });

        trackingFacade.recordActivity(
                shipment.getId(),
                shipment.getAwbCode(),
                "3",
                "3",
                "PICKUP SCHEDULED",
                "Pickup scheduled for " + scheduledDate + " (" + tokenNo + ")",
                "Seller Pickup Location");

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "PICKUP_SCHEDULED",
                String.valueOf(shipment.getId()),
                "Pickup Scheduled for AWB " + shipment.getAwbCode(),
                "Pickup scheduled on " + scheduledDate + " for Shipment #" + shipment.getId()
                        + " (AWB: " + shipment.getAwbCode() + "). Token: " + tokenNo));

        return PickupGenerateResponse.builder()
                .pickupStatus(1)
                .response(PickupGenerateResponse.PickupData.builder()
                        .pickupScheduledDate(scheduledDate)
                        .pickupTokenNumber(tokenNo)
                        .status(3)
                        .others("{\"courier\":\"" + SandboxUtils.nonNullOrEmpty(shipment.getCourierName()) + "\"}")
                        .pickupGeneratedDate(AssignedDateTime.from(nowIst))
                        .data("Your pickup has been scheduled successfully.")
                        .build())
                .build();
    }

    @Transactional
    public MessageResponse uploadBlockedPincodes(AuthUserPrincipal principal, BlockedPincodeUploadRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String action = req != null && req.getAction() != null ? req.getAction().trim().toLowerCase() : null;
        List<String> pincodes = req != null && req.getPostcode() != null ? req.getPostcode().getDeliveryBlocked() : null;
        ShiprocketValidation.requireNonBlank(action, "action", errors);
        ShiprocketValidation.requireNonEmptyList(pincodes, "postcode.delivery_blocked", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (!"block".equals(action) && !"unblock".equals(action)) {
            throw new ValidationApiException("Invalid action", Map.of("action", List.of("Action must be 'block' or 'unblock'.")));
        }

        if ("unblock".equals(action)) {
            for (String pin : pincodes) {
                if (pin == null || !pin.trim().matches("\\d{6}")) {
                    throw new ValidationApiException("Malformed pincode in unblock request: " + pin,
                            Map.of("postcode.delivery_blocked", List.of("Invalid 6-digit pincode: " + pin)));
                }
            }
            for (String pin : pincodes) {
                courierFacade.upsertBlockedPincode(companyId, pin.trim(), false);
            }
            return MessageResponse.builder().message("Pincodes unblocked successfully.").build();
        }

        int savedCount = 0;
        for (String pin : pincodes) {
            if (pin != null && pin.trim().matches("\\d{6}")) {
                courierFacade.upsertBlockedPincode(companyId, pin.trim(), true);
                savedCount++;
            }
        }
        return MessageResponse.builder()
                .message("Blocked pincodes processed (" + savedCount + " valid pincode(s) saved).")
                .build();
    }

    @Transactional(readOnly = true)
    public Object getBlockedPincodes(
            AuthUserPrincipal principal,
            Integer isDownload,
            String search,
            Integer perPage,
            Integer currentPage) {
        Long companyId = principal.getCompanyId();
        if (isDownload != null && isDownload == 1) {
            boolean hasAny = !courierFacade.findAllBlockedPincodes(companyId).isEmpty();
            String url = hasAny
                    ? sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/blocked-pincodes/" + companyId
                    : null;
            return Map.of("data", Collections.singletonMap("url", url));
        }

        if (search != null && !search.trim().isEmpty()) {
            List<String> matched = courierFacade.searchBlockedPincodesByPrefix(companyId, search.trim()).stream()
                    .map(BlockedPincodeDto::getPincode)
                    .toList();
            return Map.of("data", Map.of("delivery_blocked", matched));
        }

        Map<String, List<String>> errors = new LinkedHashMap<>();
        List<String> msgParts = new ArrayList<>();
        if (perPage != null && perPage < 1) {
            errors.put("per_page", List.of("The per page must be at least 1."));
            msgParts.add("The per page must be at least 1.");
        }
        if (currentPage != null && currentPage < 1) {
            errors.put("current_page", List.of("The current page must be at least 1."));
            msgParts.add("The current page must be at least 1.");
        }
        if (!errors.isEmpty()) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, 400, String.join(" ", msgParts), errors);
        }

        int size = perPage != null ? Math.min(perPage, 15) : 15;
        int pageNum = currentPage != null ? currentPage : 1;
        Page<BlockedPincodeDto> page = courierFacade.getBlockedPincodes(companyId, PageRequest.of(pageNum - 1, size));
        return BlockedPincodeListResponse.builder()
                .data(BlockedPincodeListResponse.BlockedData.builder()
                        .deliveryBlocked(page.getContent().stream().map(BlockedPincodeDto::getPincode).toList())
                        .total(page.getTotalElements())
                        .perPage(size)
                        .currentPage(pageNum)
                        .lastPage(Math.max(1, page.getTotalPages()))
                        .build())
                .build();
    }

    private CourierDto selectCourier(Long courierId, boolean international) {
        if (courierId != null) {
            CourierDto courier = courierFacade.findCourierById(courierId)
                    .orElseThrow(() -> new ValidationApiException("Courier not found",
                            Map.of("courier_id", List.of("Courier id " + courierId + " does not exist."))));
            if (international && !courier.isInternational()) {
                throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Uh-oh! Invalid Courier for international shipment!");
            }
            return courier;
        }
        return courierFacade.findActiveCouriers().stream()
                .filter(c -> !international || c.isInternational())
                .findFirst()
                .orElseGet(() -> courierFacade.findActiveCouriers().stream().findFirst()
                        .orElseThrow(() -> new ShiprocketApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No active couriers configured")));
    }

    private String resolvePickupDate(List<String> requestedDates) {
        if (requestedDates != null && !requestedDates.isEmpty() && requestedDates.get(0) != null && !requestedDates.get(0).isBlank()) {
            try {
                LocalDate parsed = LocalDate.parse(requestedDates.get(0).trim());
                if (parsed.getDayOfWeek().getValue() == 7) {
                    parsed = parsed.plusDays(1);
                }
                return parsed + " 14:00:00";
            } catch (Exception ignored) {
            }
        }
        LocalDate tomorrow = SandboxUtils.nowIst().toLocalDate().plusDays(1);
        if (tomorrow.getDayOfWeek().getValue() == 7) {
            tomorrow = tomorrow.plusDays(1);
        }
        return tomorrow + " 14:00:00";
    }

    private AssignAwbResponse.ShippedBy buildShippedBy(OrderDto order, PickupLocationDto pickup) {
        return AssignAwbResponse.ShippedBy.builder()
                .shipperCompanyName(order.getCompanyName())
                .shipperAddress1(pickup != null ? pickup.getAddress() : "Primary Warehouse")
                .shipperAddress2(pickup != null ? SandboxUtils.nonNullOrEmpty(pickup.getAddress2()) : "")
                .shipperCity(pickup != null ? pickup.getCity() : "New Delhi")
                .shipperState(pickup != null ? pickup.getState() : "Delhi")
                .shipperCountry(pickup != null ? pickup.getCountry() : "India")
                .shipperPostcode(pickup != null ? pickup.getPinCode() : SandboxUtils.nonNullOrEmpty(order.getPickupPincode()))
                .shipperFirstMileActivated(1)
                .shipperPhone(pickup != null ? pickup.getPhone() : "9999999999")
                .lat(pickup != null ? SandboxUtils.nonNullOrEmpty(pickup.getLat()) : "28.5450")
                .lng(pickup != null ? SandboxUtils.nonNullOrEmpty(pickup.getLng()) : "77.2732")
                .shipperEmail(pickup != null ? pickup.getEmail() : sandboxProperties.getMail().getFrom())
                .rtoCompanyName(order.getCompanyName())
                .rtoAddress1(pickup != null ? pickup.getAddress() : "Primary Warehouse")
                .rtoAddress2(pickup != null ? SandboxUtils.nonNullOrEmpty(pickup.getAddress2()) : "")
                .rtoCity(pickup != null ? pickup.getCity() : "New Delhi")
                .rtoState(pickup != null ? pickup.getState() : "Delhi")
                .rtoCountry(pickup != null ? pickup.getCountry() : "India")
                .rtoPostcode(pickup != null ? pickup.getPinCode() : SandboxUtils.nonNullOrEmpty(order.getPickupPincode()))
                .rtoPhone(pickup != null ? pickup.getPhone() : "9999999999")
                .rtoEmail(pickup != null ? pickup.getEmail() : sandboxProperties.getMail().getFrom())
                .build();
    }
}
