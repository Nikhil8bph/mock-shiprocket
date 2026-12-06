package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ShiprocketApiException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.OrderFacade;
import com.woodmistri.shiprocketmock.facade.PickupLocationFacade;
import com.woodmistri.shiprocketmock.facade.ShipmentFacade;
import com.woodmistri.shiprocketmock.facade.TrackingFacade;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentFacade shipmentFacade;
    private final OrderFacade orderFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final TrackingFacade trackingFacade;
    private final OrderService orderService;
    private final ReturnExchangeService returnExchangeService;
    private final CourierService courierService;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional(readOnly = true)
    public ShipmentListResponse listShipments(
            AuthUserPrincipal principal,
            Integer page,
            Integer perPage,
            String sort,
            String sortBy,
            String filterBy,
            String filter) {
        Long companyId = principal.getCompanyId();
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "status".equalsIgnoreCase(sortBy) ? "status" : "id";

        String statusFilter = "status".equalsIgnoreCase(filterBy) ? filter : null;
        String awbFilter = "awb".equalsIgnoreCase(filterBy) ? filter : null;
        Long orderIdFilter = "order_id".equalsIgnoreCase(filterBy) ? SandboxUtils.parseFlexibleLong(filter, null) : null;

        Page<ShipmentDto> pageResult = shipmentFacade.searchShipments(
                companyId, statusFilter, awbFilter, orderIdFilter,
                PageRequest.of(pageNum - 1, size, Sort.by(direction, sortField)));

        List<ShipmentListResponse.ShipmentSummary> summaries = pageResult.getContent().stream()
                .map(s -> {
                    OrderDto order = orderFacade.findByCompanyIdAndId(companyId, s.getOrderId()).orElse(null);
                    List<ShipmentListResponse.ShipmentProduct> products = order == null
                            ? Collections.emptyList()
                            : order.getItems().stream()
                            .map(i -> ShipmentListResponse.ShipmentProduct.builder()
                                    .name(i.getName())
                                    .sku(i.getSku())
                                    .quantity(i.getUnits())
                                    .build())
                            .toList();
                    return ShipmentListResponse.ShipmentSummary.builder()
                            .id(s.getId())
                            .orderId(s.getOrderId())
                            .number(order != null ? order.getChannelOrderId() : String.valueOf(s.getOrderId()))
                            .code(s.getCourierName())
                            .awb(SandboxUtils.nonNullOrEmpty(s.getAwbCode()))
                            .status(s.getStatus())
                            .createdAt(SandboxUtils.formatDisplay(s.getCreatedAt()))
                            .channelId(order != null ? order.getChannelId() : null)
                            .channelName(order != null ? order.getChannelName() : "CUSTOM")
                            .baseChannelCode(order != null ? order.getBaseChannelCode() : "CS")
                            .paymentMethod(order != null ? order.getPaymentMethod().toLowerCase() : "prepaid")
                            .products(products)
                            .build();
                })
                .toList();

        return ShipmentListResponse.builder()
                .data(summaries)
                .meta(OrderService.buildPagination(pageResult, pageNum, size))
                .build();
    }

    @Transactional(readOnly = true)
    public ShipmentDetailResponse getShipmentDetails(AuthUserPrincipal principal, Long shipmentId) {
        Long companyId = principal.getCompanyId();
        ShipmentDto s = shipmentFacade.findByCompanyIdAndId(companyId, shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));
        OrderDto order = orderFacade.findByCompanyIdAndId(companyId, s.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for shipment: " + shipmentId));

        int totalUnits = order.getItems().stream().mapToInt(OrderItemDto::getUnits).sum();

        String freightStr = s.getFreightCharge() != null
                ? s.getFreightCharge().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()
                : "0.00";

        return ShipmentDetailResponse.builder()
                .data(ShipmentDetailResponse.ShipmentDetail.builder()
                        .id(s.getId())
                        .orderId(order.getId())
                        .channelId(order.getChannelId())
                        .companyId(companyId)
                        .invoiceNo(order.getInvoiceNumber() != null ? order.getInvoiceNumber() : "INV-" + order.getId())
                        .invoiceDate(SandboxUtils.formatSql(order.getCreatedAt()))
                        .courier(SandboxUtils.nonNullOrEmpty(s.getCourierName()))
                        .srCourierId(s.getCourierCompanyId())
                        .awb(SandboxUtils.nonNullOrEmpty(s.getAwbCode()))
                        .awbAssignDate(s.getAwbAssignedDate() != null ? SandboxUtils.formatSql(s.getAwbAssignedDate()) : "")
                        .pickupGeneratedDate(s.isPickupGenerated() ? SandboxUtils.nonNullOrEmpty(s.getPickupScheduledDate()) : "")
                        .pickupTokenNumber(SandboxUtils.nonNullOrEmpty(s.getPickupTokenNumber()))
                        .method(order.getPaymentMethod().toLowerCase())
                        .weight(String.valueOf(s.getWeight()))
                        .dimensions(s.getDimensions())
                        .quantity(Math.max(1, totalUnits))
                        .cost(freightStr)
                        .tax(order.getTax().toPlainString())
                        .codCharges("0.00")
                        .total(order.getTotal().toPlainString())
                        .shippingAddress(ShipmentDetailResponse.ShippingAddress.builder()
                                .city(order.getShippingCity())
                                .state(order.getShippingState())
                                .address(order.getShippingAddress())
                                .address2(SandboxUtils.nonNullOrEmpty(order.getShippingAddress2()))
                                .country(order.getShippingCountry())
                                .pincode(order.getShippingPincode())
                                .companyName(SandboxUtils.nonNullOrEmpty(order.getCompanyName()))
                                .build())
                        .customerDetails(ShipmentDetailResponse.CustomerDetails.builder()
                                .name(order.getShippingCustomerName())
                                .email(order.getShippingEmail())
                                .phone(order.getShippingPhone())
                                .build())
                        .status(s.getStatusCode())
                        .shippedDate(SandboxUtils.formatSql(s.getShippedDate()))
                        .deliveredDate(SandboxUtils.formatSql(s.getDeliveredDate()))
                        .labelUrl(SandboxUtils.nonNullOrEmpty(s.getLabelUrl()))
                        .manifestUrl(SandboxUtils.nonNullOrEmpty(s.getManifestUrl()))
                        .createdAt(AssignedDateTime.from(s.getCreatedAt()))
                        .updatedAt(AssignedDateTime.from(s.getUpdatedAt()))
                        .build())
                .build();
    }

    @Transactional
    public MessageResponse cancelShipments(AuthUserPrincipal principal, CancelShipmentRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<String> awbs = req != null ? req.getAwbs() : null;
        ShiprocketValidation.requireNonEmptyList(awbs, "awbs", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (awbs.size() > 2000) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Maximum 2000 AWBs allowed per request.");
        }

        List<ShipmentDto> shipments = shipmentFacade.findByCompanyIdAndAwbs(companyId, awbs);
        if (shipments.isEmpty()) {
            throw new ResourceNotFoundException("No matching shipments found for AWBs: " + awbs);
        }

        for (ShipmentDto shipment : shipments) {
            shipment.setStatus("CANCELED");
            shipment.setStatusCode(5);
            shipmentFacade.saveShipment(shipment);
            trackingFacade.recordActivity(
                    shipment.getId(),
                    shipment.getAwbCode(),
                    "5",
                    "5",
                    "CANCELED",
                    "Shipment cancelled via AWB cancellation API",
                    "Seller Hub");
        }

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "SHIPMENT_CANCELED",
                awbs.toString(),
                "Shipment(s) Cancelled: " + awbs,
                "Cancelled shipment(s) for AWBs: " + awbs));

        return MessageResponse.builder()
                .message("Bulk Shipment cancellation is in progress. Please wait for sometime.")
                .build();
    }

    @Transactional
    public WrapperShipmentResponse forwardWrapper(AuthUserPrincipal principal, CreateOrderRequest req) {
        Long companyId = principal.getCompanyId();
        int pickupAdded = 0;

        if (req.getVendorDetails() != null && req.getVendorDetails().getPickupLocation() != null
                && !req.getVendorDetails().getPickupLocation().isBlank()) {
            CreateOrderRequest.VendorDetailsRequest vd = req.getVendorDetails();
            String locName = vd.getPickupLocation().trim();
            if (pickupLocationFacade.findByCompanyIdAndName(companyId, locName).isEmpty()) {
                PickupLocationDto pickup = new PickupLocationDto();
                pickup.setCompanyId(companyId);
                pickup.setPickupLocation(locName);
                pickup.setPickupCode(locName.toUpperCase().replaceAll("[^A-Z0-9]", "_"));
                pickup.setName(vd.getName() != null ? vd.getName() : "Vendor");
                pickup.setEmail(vd.getEmail() != null ? vd.getEmail() : sandboxProperties.getMail().getFrom());
                pickup.setPhone(vd.getPhone() != null ? String.valueOf(vd.getPhone()) : "9999999999");
                pickup.setAddress(vd.getAddress() != null ? vd.getAddress() : "Vendor Address");
                pickup.setAddress2(vd.getAddress2());
                pickup.setCity(vd.getCity() != null ? vd.getCity() : "New Delhi");
                pickup.setState(vd.getState() != null ? vd.getState() : "Delhi");
                pickup.setCountry(vd.getCountry() != null ? vd.getCountry() : "India");
                pickup.setPinCode(vd.getPinCode() != null ? String.valueOf(vd.getPinCode()) : "110002");
                pickup.setStatus(1);
                pickup.setPhoneVerified(1);
                pickup.setIsPrimaryLocation(0);
                pickupLocationFacade.save(pickup);
                pickupAdded = 1;
            }
            req.setPickupLocation(locName);
        }

        OrderCreateResponse orderRes = orderService.createCustomOrder(principal, req);

        AssignAwbRequest awbReq = new AssignAwbRequest();
        awbReq.setShipmentId(orderRes.getShipmentId());
        awbReq.setCourierId(req.getCourierId());
        AssignAwbResponse awbRes = courierService.assignAwb(principal, awbReq, false);
        AssignAwbResponse.AwbData awbData = awbRes.getResponse().getData();

        boolean doPickup = SandboxUtils.parseFlexibleBoolean(req.getRequestPickup(), true);
        boolean doLabel = SandboxUtils.parseFlexibleBoolean(req.getPrintLabel(), true);
        boolean doManifest = SandboxUtils.parseFlexibleBoolean(req.getGenerateManifest(), true);

        String pickupScheduledDate = null;
        String pickupToken = null;
        if (doPickup) {
            PickupRequest pReq = new PickupRequest();
            pReq.setShipmentId(List.of(orderRes.getShipmentId()));
            PickupGenerateResponse pickupRes = courierService.generatePickup(principal, pReq);
            pickupScheduledDate = pickupRes.getResponse().getPickupScheduledDate();
            pickupToken = pickupRes.getResponse().getPickupTokenNumber();
        }

        ShipmentDto updatedShipment = shipmentFacade.findByCompanyIdAndId(companyId, orderRes.getShipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
        String labelUrl = null;
        String manifestUrl = null;
        if (doLabel) {
            labelUrl = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/label/" + updatedShipment.getId();
            updatedShipment.setLabelUrl(labelUrl);
        }
        if (doManifest) {
            manifestUrl = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/manifest/" + updatedShipment.getId();
            updatedShipment.setManifestUrl(manifestUrl);
            updatedShipment.setManifestGenerated(true);
        }
        shipmentFacade.saveShipment(updatedShipment);

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "FORWARD_WRAPPER_COMPLETED",
                awbData.getAwbCode(),
                "Forward Wrapper Completed: Order #" + orderRes.getOrderId() + " | AWB " + awbData.getAwbCode(),
                "One-click Forward Shipment created:\nOrder ID: " + orderRes.getOrderId()
                        + "\nShipment ID: " + orderRes.getShipmentId()
                        + "\nAWB: " + awbData.getAwbCode() + " (" + awbData.getCourierName() + ")"
                        + (labelUrl != null ? "\nLabel: " + labelUrl : "")
                        + (manifestUrl != null ? "\nManifest: " + manifestUrl : "")));

        return WrapperShipmentResponse.builder()
                .status(1)
                .payload(WrapperShipmentResponse.WrapperPayload.builder()
                        .pickupLocationAdded(pickupAdded)
                        .orderCreated(1)
                        .awbGenerated(1)
                        .labelGenerated(doLabel ? 1 : 0)
                        .pickupGenerated(doPickup ? 1 : 0)
                        .manifestGenerated(doManifest ? 1 : 0)
                        .pickupScheduledDate(pickupScheduledDate)
                        .pickupBookedDate(SandboxUtils.formatSqlNow())
                        .orderId(orderRes.getOrderId())
                        .shipmentId(orderRes.getShipmentId())
                        .awbCode(awbData.getAwbCode())
                        .courierCompanyId(awbData.getCourierCompanyId())
                        .courierName(awbData.getCourierName())
                        .assignedDateTime(awbData.getAssignedDateTime())
                        .appliedWeight(awbData.getAppliedWeight())
                        .cod(awbData.getCod())
                        .labelUrl(labelUrl)
                        .manifestUrl(manifestUrl)
                        .routingCode(awbData.getRoutingCode())
                        .rtoRoutingCode(awbData.getRtoRoutingCode())
                        .pickupTokenNumber(pickupToken)
                        .build())
                .build();
    }

    @Transactional
    public WrapperShipmentResponse returnWrapper(AuthUserPrincipal principal, CreateReturnOrderRequest req) {
        OrderCreateResponse orderRes = returnExchangeService.createReturnOrder(principal, req);

        AssignAwbRequest awbReq = new AssignAwbRequest();
        awbReq.setShipmentId(orderRes.getShipmentId());
        awbReq.setIsReturn(1);
        AssignAwbResponse awbRes = courierService.assignAwb(principal, awbReq, false);
        AssignAwbResponse.AwbData awbData = awbRes.getResponse().getData();

        boolean doPickup = SandboxUtils.parseFlexibleBoolean(req.getRequestPickup(), true);
        String pickupScheduledDate = null;
        String pickupToken = null;
        if (doPickup) {
            PickupRequest pReq = new PickupRequest();
            pReq.setShipmentId(List.of(orderRes.getShipmentId()));
            PickupGenerateResponse pickupRes = courierService.generatePickup(principal, pReq);
            pickupScheduledDate = pickupRes.getResponse().getPickupScheduledDate();
            pickupToken = pickupRes.getResponse().getPickupTokenNumber();
        }

        return WrapperShipmentResponse.builder()
                .status(1)
                .payload(WrapperShipmentResponse.WrapperPayload.builder()
                        .orderCreated(1)
                        .awbGenerated(1)
                        .pickupGenerated(doPickup ? 1 : 0)
                        .pickupScheduledDate(pickupScheduledDate)
                        .pickupBookedDate(SandboxUtils.formatSqlNow())
                        .orderId(orderRes.getOrderId())
                        .shipmentId(orderRes.getShipmentId())
                        .awbCode(awbData.getAwbCode())
                        .courierCompanyId(awbData.getCourierCompanyId())
                        .courierName(awbData.getCourierName())
                        .assignedDateTime(awbData.getAssignedDateTime())
                        .appliedWeight(awbData.getAppliedWeight())
                        .cod(0)
                        .isReturn(1)
                        .routingCode(awbData.getRoutingCode())
                        .rtoRoutingCode(awbData.getRtoRoutingCode())
                        .pickupTokenNumber(pickupToken)
                        .build())
                .build();
    }
}
