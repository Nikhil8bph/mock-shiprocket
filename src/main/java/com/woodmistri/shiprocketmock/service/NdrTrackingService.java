package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.NdrActionRequest;
import com.woodmistri.shiprocketmock.dtos.request.RaiseNdrSandboxRequest;
import com.woodmistri.shiprocketmock.dtos.request.TrackMultipleAwbsRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.NdrFacade;
import com.woodmistri.shiprocketmock.facade.OrderFacade;
import com.woodmistri.shiprocketmock.facade.ShipmentFacade;
import com.woodmistri.shiprocketmock.facade.TrackingFacade;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class NdrTrackingService {

    private final NdrFacade ndrFacade;
    private final ShipmentFacade shipmentFacade;
    private final OrderFacade orderFacade;
    private final TrackingFacade trackingFacade;
    private final ApiMapper apiMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional(readOnly = true)
    public NdrListResponse getAllNdrs(Integer page, Integer perPage, String search, String from, String to) {
        if (search != null && !search.isBlank()) {
            List<NdrCaseDto> byAwb = ndrFacade.findByAwbCode(search.trim());
            List<NdrListResponse.NdrItem> items = byAwb.stream().map(apiMapper::toNdrItem).toList();
            return NdrListResponse.builder()
                    .data(items)
                    .meta(PaginationMeta.of(items.size(), items.size(), Math.max(1, items.size()), 1, 1, null))
                    .build();
        }
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        java.time.LocalDateTime fromDt = parseBoundaryDate(from, true);
        java.time.LocalDateTime toDt = parseBoundaryDate(to, false);
        Page<NdrCaseDto> result = (fromDt != null || toDt != null)
                ? ndrFacade.findByDateRange(fromDt, toDt, PageRequest.of(pageNum - 1, size))
                : ndrFacade.findAll(PageRequest.of(pageNum - 1, size));
        return NdrListResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toNdrItem).toList())
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }

    @Transactional(readOnly = true)
    public NdrListResponse getNdrByAwb(String awb) {
        List<NdrCaseDto> cases = ndrFacade.findByAwbCode(awb);
        if (cases.isEmpty()) {
            throw new ResourceNotFoundException("NDR record not found for AWB: " + awb);
        }
        List<NdrListResponse.NdrItem> items = cases.stream().map(apiMapper::toNdrItem).toList();
        return NdrListResponse.builder()
                .data(items)
                .meta(PaginationMeta.of(items.size(), items.size(), Math.max(1, items.size()), 1, 1, null))
                .build();
    }

    @Transactional
    public NdrActionResponse actionNdr(String awb, NdrActionRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String action = req != null ? SandboxUtils.safeString(req.getAction()) : null;
        String comment = req != null && SandboxUtils.safeString(req.getComments()) != null
                ? SandboxUtils.safeString(req.getComments())
                : (req != null ? SandboxUtils.safeString(req.getRemarks()) : null);
        ShiprocketValidation.requireNonBlank(action, "action", errors);
        ShiprocketValidation.requireNonBlank(comment, "comments", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<NdrCaseDto> cases = ndrFacade.findByAwbCode(awb);
        if (cases.isEmpty()) {
            throw new ResourceNotFoundException("NDR record not found for AWB: " + awb);
        }

        NdrCaseDto ndr = cases.get(0);
        String normalizedAction = action.toLowerCase();
        if ("re-attempt".equals(normalizedAction) || "reattempt".equals(normalizedAction)) {
            ndr.setStatus("Re-attempt Scheduled");
            ndr.setStatusCode(2);
            ndr.setEscalationStatus("REATTEMPT_REQUESTED");
            ndr.setAttempts(ndr.getAttempts() + 1);
        } else if ("return".equals(normalizedAction) || "rto".equals(normalizedAction)) {
            ndr.setStatus("RTO Initiated");
            ndr.setStatusCode(4);
            ndr.setEscalationStatus("RTO");
        } else if ("fake-attempt".equals(normalizedAction)) {
            ndr.setStatus("Escalated - Fake Attempt");
            ndr.setStatusCode(3);
            ndr.setEscalationStatus("ESCALATED");
        } else {
            throw new ValidationApiException("Invalid NDR action",
                    Map.of("action", List.of("Allowed actions: re-attempt, return, fake-attempt.")));
        }

        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            ndr.setCustomerPhone(req.getPhone().trim());
        }
        if (req.getAddress1() != null && !req.getAddress1().isBlank()) {
            ndr.setCustomerAddress(req.getAddress1().trim());
        }
        if (req.getAddress2() != null && !req.getAddress2().isBlank()) {
            ndr.setCustomerAddress2(req.getAddress2().trim());
        }

        NdrHistoryDto hist = new NdrHistoryDto();
        hist.setNdrReason(ndr.getReason());
        hist.setActionBy(1);
        hist.setNdrAttempt(ndr.getAttempts());
        hist.setMedium("API");
        hist.setNdrPushStatus(1);
        hist.setActionTaken(normalizedAction);
        hist.setComment(comment);
        hist.setProofRecording(SandboxUtils.safeString(req.getProofAudio()));
        hist.setProofImage(SandboxUtils.safeString(req.getProofImage()));
        hist.setSmsResponse("Action accepted: " + normalizedAction);
        hist.setNdrRaisedAt(SandboxUtils.formatSqlNow());

        ndrFacade.addHistoryAndSave(ndr, hist);

        trackingFacade.recordActivity(
                ndr.getShipmentId(),
                ndr.getAwbCode(),
                String.valueOf(ndr.getStatusCode()),
                "NDR",
                ndr.getStatus(),
                "Seller NDR action '" + normalizedAction + "': " + comment,
                ndr.getCustomerCity());

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "NDR_ACTION",
                awb,
                "NDR Action '" + normalizedAction + "' for AWB " + awb,
                "Action: " + normalizedAction + "\nComments: " + comment + "\nNew Status: " + ndr.getStatus()));

        return NdrActionResponse.builder()
                .status("NDR action '" + normalizedAction + "' queued successfully for AWB " + awb)
                .build();
    }

    @Transactional
    public NdrListResponse raiseNdrSandbox(AuthUserPrincipal principal, RaiseNdrSandboxRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getAwbCode() : null, "awb_code", errors);
        ShiprocketValidation.throwIfAny(errors);

        String awb = req.getAwbCode().trim();
        ShipmentDto shipment = shipmentFacade.findByCompanyIdAndAwb(principal.getCompanyId(), awb)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for AWB: " + awb));
        OrderDto order = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), shipment.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for shipment"));

        String reason = req.getReason() != null && !req.getReason().isBlank() ? req.getReason().trim() : "Customer Not Available";
        String nowSql = SandboxUtils.formatSqlNow();

        NdrCaseDto ndr = new NdrCaseDto();
        ndr.setShipmentId(shipment.getId());
        ndr.setOrderId(order.getId());
        ndr.setCustomerName(SandboxUtils.nonNullOrEmpty(order.getShippingCustomerName()));
        ndr.setCustomerEmail(SandboxUtils.nonNullOrEmpty(order.getShippingEmail()));
        ndr.setCustomerPhone(SandboxUtils.nonNullOrEmpty(order.getShippingPhone()));
        ndr.setCustomerAddress(SandboxUtils.nonNullOrEmpty(order.getShippingAddress()));
        ndr.setCustomerAddress2(SandboxUtils.nonNullOrEmpty(order.getShippingAddress2()));
        ndr.setCustomerCity(SandboxUtils.nonNullOrEmpty(order.getShippingCity()));
        ndr.setCustomerState(SandboxUtils.nonNullOrEmpty(order.getShippingState()));
        ndr.setCustomerPincode(SandboxUtils.nonNullOrEmpty(order.getShippingPincode()));
        ndr.setPaymentStatus("cod".equalsIgnoreCase(order.getPaymentMethod()) ? "COD" : "PREPAID");
        ndr.setStatus("Action Required");
        ndr.setStatusCode(1);
        ndr.setPaymentMethod(order.getPaymentMethod().toLowerCase());
        ndr.setReason(reason);
        ndr.setAttempts(1);
        ndr.setNdrRaisedAt(nowSql);
        ndr.setCourier(SandboxUtils.nonNullOrEmpty(shipment.getCourierName()));
        ndr.setAwbCode(awb);
        ndr.setEscalationStatus("OPEN");
        ndr.setProductName(order.getItems().isEmpty() ? "Item" : order.getItems().get(0).getName());
        ndr.setProductPrice(order.getTotal().toPlainString());
        ndr.setShipmentChannelId(order.getChannelId() != null ? order.getChannelId() : 1L);

        NdrHistoryDto history = new NdrHistoryDto();
        history.setNdrReason(reason);
        history.setActionBy(3);
        history.setNdrAttempt(1);
        history.setMedium("SANDBOX");
        history.setNdrPushStatus(0);
        history.setActionTaken("NDR Raised");
        history.setComment(req.getComments() != null ? req.getComments() : "Raised in sandbox");
        history.setSmsResponse("Pending");
        history.setNdrRaisedAt(nowSql);

        NdrCaseDto saved = ndrFacade.createWithHistory(ndr, history);
        trackingFacade.recordActivity(shipment.getId(), awb, "20", "20", "NDR",
                "NDR raised: " + reason, order.getShippingCity());

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "NDR_RAISED",
                awb,
                "NDR Raised for AWB " + awb,
                "NDR raised in sandbox for AWB " + awb + ". Reason: " + reason));

        return NdrListResponse.builder().data(List.of(apiMapper.toNdrItem(saved))).build();
    }

    @Transactional(readOnly = true)
    public TrackingResponse trackByAwb(AuthUserPrincipal principal, String awbCode) {
        Optional<ShipmentDto> opt = shipmentFacade.findByCompanyIdAndAwb(principal.getCompanyId(), awbCode);
        if (opt.isEmpty()) {
            return TrackingResponse.builder()
                    .trackingData(TrackingResponse.TrackingData.builder()
                            .trackStatus(0)
                            .error("Aahh! There is no activities found in our DB. Please have some patience it will be updated soon.")
                            .build())
                    .build();
        }
        ShipmentDto shipment = opt.get();
        OrderDto order = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), shipment.getOrderId()).orElse(null);
        List<TrackingActivityDto> activities = trackingFacade.findByAwbCode(awbCode);
        return buildTrackingResponse(shipment, order, activities);
    }

    @Transactional(readOnly = true)
    public Map<String, TrackingResponse> trackMultipleAwbs(AuthUserPrincipal principal, TrackMultipleAwbsRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<String> awbs = req != null ? req.getAwbs() : null;
        ShiprocketValidation.requireNonEmptyList(awbs, "awbs", errors);
        ShiprocketValidation.throwIfAny(errors);

        Map<String, TrackingResponse> result = new LinkedHashMap<>();
        for (String awb : awbs.stream().limit(50).toList()) {
            Optional<ShipmentDto> opt = shipmentFacade.findByCompanyIdAndAwb(principal.getCompanyId(), awb);
            if (opt.isPresent()) {
                ShipmentDto s = opt.get();
                OrderDto o = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), s.getOrderId()).orElse(null);
                result.put(awb, buildTrackingResponse(s, o, trackingFacade.findByAwbCode(awb)));
            } else {
                result.put(awb, TrackingResponse.builder()
                        .trackingData(TrackingResponse.TrackingData.builder()
                                .trackStatus(0)
                                .error("Aahh! There is no activities found in our DB. Please have some patience it will be updated soon.")
                                .build())
                        .build());
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public TrackingResponse trackByShipmentId(AuthUserPrincipal principal, Long shipmentId) {
        Optional<ShipmentDto> opt = shipmentFacade.findByCompanyIdAndId(principal.getCompanyId(), shipmentId);
        if (opt.isEmpty()) {
            return TrackingResponse.builder()
                    .trackingData(TrackingResponse.TrackingData.builder()
                            .trackStatus(0)
                            .error("Aahh! There is no activities found in our DB. Please have some patience it will be updated soon.")
                            .build())
                    .build();
        }
        ShipmentDto shipment = opt.get();
        OrderDto order = orderFacade.findByCompanyIdAndId(principal.getCompanyId(), shipment.getOrderId()).orElse(null);
        return buildTrackingResponse(shipment, order, trackingFacade.findByShipmentId(shipmentId));
    }

    private java.time.LocalDateTime parseBoundaryDate(String raw, boolean startOfDay) {
        if (raw == null || raw.isBlank() || raw.trim().length() < 10) {
            return null;
        }
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(raw.trim().substring(0, 10));
            return startOfDay ? date.atStartOfDay() : date.atTime(23, 59, 59);
        } catch (Exception ex) {
            return null;
        }
    }

    @Transactional(readOnly = true)
    public List<TrackingResponse> trackByOrderId(AuthUserPrincipal principal, String orderIdParam, Long channelId) {
        Long companyId = principal.getCompanyId();
        Long numericId = SandboxUtils.parseFlexibleLong(orderIdParam, null);
        Optional<OrderDto> orderOpt = numericId != null
                ? orderFacade.findByCompanyIdAndId(companyId, numericId)
                : Optional.empty();
        if (orderOpt.isEmpty()) {
            orderOpt = orderFacade.findByCompanyIdAndChannelOrderId(companyId, orderIdParam);
        }
        OrderDto order = orderOpt.orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderIdParam));
        List<ShipmentDto> shipments = shipmentFacade.findByCompanyIdAndOrderId(companyId, order.getId());
        return shipments.stream()
                .map(s -> buildTrackingResponse(s, order, trackingFacade.findByShipmentId(s.getId())))
                .toList();
    }

    public TrackingResponse buildTrackingResponse(ShipmentDto s, OrderDto order, List<TrackingActivityDto> activities) {
        List<TrackingResponse.ShipmentTrackActivityItem> activityItems = activities.stream()
                .map(a -> TrackingResponse.ShipmentTrackActivityItem.builder()
                        .date(a.getActivityDate())
                        .status(a.getStatusCode())
                        .activity(a.getActivity())
                        .location(a.getLocation())
                        .srStatus(a.getSrStatus())
                        .srStatusLabel(a.getSrStatusLabel())
                        .build())
                .toList();

        TrackingResponse.ShipmentTrackItem trackItem = TrackingResponse.ShipmentTrackItem.builder()
                .id(s.getId())
                .awbCode(SandboxUtils.nonNullOrEmpty(s.getAwbCode()))
                .courierCompanyId(s.getCourierCompanyId())
                .shipmentId(s.getId())
                .orderId(s.getOrderId())
                .pickupDate(SandboxUtils.nonNullOrEmpty(s.getPickupScheduledDate()))
                .deliveredDate(SandboxUtils.formatSql(s.getDeliveredDate()))
                .weight(String.valueOf(s.getWeight()))
                .packages(1)
                .currentStatus(s.getStatus())
                .deliveredTo(order != null ? order.getShippingCity() : "")
                .destination(order != null ? order.getShippingCity() : "")
                .consigneeName(order != null ? order.getShippingCustomerName() : "")
                .origin(order != null ? order.getPickupLocation() : "")
                .courierAgentDetails("Sandbox Courier Hub")
                .courierName(SandboxUtils.nonNullOrEmpty(s.getCourierName()))
                .edd(SandboxUtils.nonNullOrEmpty(s.getEtd()))
                .pod(SandboxUtils.nonNullOrEmpty(s.getPod()))
                .podStatus("")
                .build();

        return TrackingResponse.builder()
                .trackingData(TrackingResponse.TrackingData.builder()
                        .trackStatus(s.getAwbCode() != null && !s.getAwbCode().isBlank() ? 1 : 0)
                        .shipmentStatus(s.getStatusCode())
                        .shipmentTrack(List.of(trackItem))
                        .shipmentTrackActivities(activityItems)
                        .trackUrl(sandboxProperties.getBaseUrl() + "/v1/external/courier/track/shipment/" + s.getId())
                        .etd(SandboxUtils.nonNullOrEmpty(s.getEtd()))
                        .build())
                .build();
    }
}
