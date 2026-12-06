package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.events.ShipmentLifecycleEvent;
import com.woodmistri.shiprocketmock.exception.ShiprocketApiException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final ShipmentFacade shipmentFacade;
    private final OrderFacade orderFacade;
    private final CourierFacade courierFacade;
    private final ListingFacade listingFacade;
    private final ApplicationEventPublisher eventPublisher;
    private final SandboxProperties sandboxProperties;

    @Transactional
    public GenerateManifestResponse generateManifest(AuthUserPrincipal principal, GenerateManifestRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> shipmentIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getShipmentId() : null);
        ShiprocketValidation.requireNonEmptyList(shipmentIds, "shipment_id", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<ShipmentDto> found = shipmentFacade.findByCompanyIdAndIds(companyId, shipmentIds);
        List<Long> failedIds = new ArrayList<>();
        String manifestUrl = null;

        for (Long id : shipmentIds) {
            ShipmentDto match = found.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
            if (match == null || match.getAwbCode() == null || match.getAwbCode().isBlank()
                    || match.getPickupTokenNumber() == null || match.getPickupTokenNumber().isBlank()) {
                failedIds.add(id);
                continue;
            }
            String url = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/manifest/" + match.getId();
            match.setManifestUrl(url);
            match.setManifestGenerated(true);
            shipmentFacade.saveShipment(match);
            if (manifestUrl == null) {
                manifestUrl = url;
            }
        }

        if (manifestUrl == null) {
            return GenerateManifestResponse.builder()
                    .status(0)
                    .message("Manifest cannot be generated; ensure AWB is assigned and pickup is requested.")
                    .checkIds(failedIds)
                    .build();
        }

        eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                "MANIFEST_GENERATED",
                shipmentIds.toString(),
                "Manifest Generated for Shipment(s) " + shipmentIds,
                "Manifest generated successfully.\nURL: " + manifestUrl));

        return GenerateManifestResponse.builder()
                .status(1)
                .manifestUrl(manifestUrl)
                .build();
    }

    @Transactional(readOnly = true)
    public PrintManifestResponse printManifest(AuthUserPrincipal principal, PrintManifestRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> orderIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getOrderIds() : null);
        ShiprocketValidation.requireNonEmptyList(orderIds, "order_ids", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<OrderDto> orders = orderFacade.findByCompanyIdAndIds(companyId, orderIds);
        boolean anyGenerated = orders.stream()
                .flatMap(o -> o.getShipments().stream())
                .anyMatch(ShipmentDto::isManifestGenerated);

        if (orders.isEmpty() || !anyGenerated) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST,
                    "Manifest needs to be generated first before printing.");
        }

        String url = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/manifest-print/" + orderIds.get(0);
        return PrintManifestResponse.builder()
                .manifestUrl(url)
                .build();
    }

    @Transactional
    public GenerateLabelResponse generateLabel(AuthUserPrincipal principal, GenerateLabelRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> shipmentIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getShipmentId() : null);
        ShiprocketValidation.requireNonEmptyList(shipmentIds, "shipment_id", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<ShipmentDto> found = shipmentFacade.findByCompanyIdAndIds(companyId, shipmentIds);
        List<Long> notCreated = new ArrayList<>();
        String labelUrl = null;

        for (Long id : shipmentIds) {
            ShipmentDto match = found.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
            if (match == null || match.getAwbCode() == null || match.getAwbCode().isBlank()) {
                notCreated.add(id);
                continue;
            }
            String url = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/label/" + match.getId();
            match.setLabelUrl(url);
            match.setLabelGenerated(true);
            shipmentFacade.saveShipment(match);
            if (labelUrl == null) {
                labelUrl = url;
            }
        }

        if (labelUrl != null) {
            eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                    "LABEL_GENERATED",
                    shipmentIds.toString(),
                    "Shipping Label Generated for Shipment(s) " + shipmentIds,
                    "Shipping label URL: " + labelUrl));
        }

        return GenerateLabelResponse.builder()
                .labelCreated(labelUrl != null ? 1 : 0)
                .labelUrl(labelUrl)
                .response(labelUrl != null ? "Label has been created successfully!" : "Unable to create label; AWB missing.")
                .notCreated(notCreated)
                .build();
    }

    @Transactional
    public GenerateInvoiceResponse generateInvoice(AuthUserPrincipal principal, GenerateInvoiceRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> orderIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getIds() : null);
        ShiprocketValidation.requireNonEmptyList(orderIds, "ids", errors);
        ShiprocketValidation.throwIfAny(errors);

        List<OrderDto> orders = orderFacade.findByCompanyIdAndIds(companyId, orderIds);
        List<Long> notCreated = new ArrayList<>();
        String invoiceUrl = null;

        for (Long id : orderIds) {
            OrderDto order = orders.stream().filter(o -> o.getId().equals(id)).findFirst().orElse(null);
            if (order == null || "CANCELED".equalsIgnoreCase(order.getStatus())) {
                notCreated.add(id);
                continue;
            }
            String url = sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/invoice/" + order.getId();
            for (ShipmentDto s : order.getShipments()) {
                s.setInvoiceUrl(url);
                shipmentFacade.saveShipment(s);
            }
            if (invoiceUrl == null) {
                invoiceUrl = url;
            }
        }

        if (invoiceUrl != null) {
            eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                    "INVOICE_GENERATED",
                    orderIds.toString(),
                    "Invoice Generated for Order(s) " + orderIds,
                    "Invoice URL: " + invoiceUrl));
        }

        return GenerateInvoiceResponse.builder()
                .invoiceCreated(invoiceUrl != null)
                .invoiceUrl(invoiceUrl)
                .notCreated(notCreated)
                .build();
    }

    @Transactional
    public GenerateCombinedLabelInvoiceResponse generateCombinedLabelInvoice(
            AuthUserPrincipal principal, GenerateCombinedLabelInvoiceRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        List<Long> shipmentIds = SandboxUtils.parseFlexibleLongList(req != null ? req.getShipmentIds() : null);
        ShiprocketValidation.requireNonEmptyList(shipmentIds, "shipment_ids", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (shipmentIds.size() > 200) {
            throw new ShiprocketApiException(HttpStatus.BAD_REQUEST, "Maximum 200 shipment_ids allowed per request.");
        }

        List<ShipmentDto> found = shipmentFacade.findByCompanyIdAndIds(companyId, shipmentIds);
        int successCount = 0;
        int errorCount = 0;

        for (Long id : shipmentIds) {
            ShipmentDto match = found.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
            if (match == null || match.getAwbCode() == null || match.getAwbCode().isBlank()) {
                errorCount++;
            } else {
                successCount++;
                match.setLabelGenerated(true);
                shipmentFacade.saveShipment(match);
            }
        }

        String fileUrl = successCount > 0
                ? sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/combined/" + shipmentIds.get(0)
                : null;
        String errorUrl = errorCount > 0
                ? sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/combined-errors/" + shipmentIds.get(0)
                : null;

        if (fileUrl != null) {
            eventPublisher.publishEvent(new ShipmentLifecycleEvent(
                    "COMBINED_LABEL_INVOICE_GENERATED",
                    shipmentIds.toString(),
                    "Combined Label + Invoice Generated",
                    "Success: " + successCount + ", Errors: " + errorCount + "\nFile URL: " + fileUrl));
        }

        return GenerateCombinedLabelInvoiceResponse.builder()
                .completed(true)
                .fileUrl(fileUrl)
                .errorFileUrl(errorUrl)
                .successCount(successCount)
                .errorCount(errorCount)
                .build();
    }

    @Transactional(readOnly = true)
    public String renderSandboxDocument(String type, String id) {
        if ("orders-export".equalsIgnoreCase(type)) {
            Long companyId = SandboxUtils.parseFlexibleLong(id, 25149L);
            List<OrderDto> orders = orderFacade.searchOrders(
                    companyId, null, null, null, null, null, null, null, null, null, null, null, null,
                    PageRequest.of(0, 100)).getContent();
            StringBuilder csv = new StringBuilder("order_id,channel_order_id,status,payment_method,total,customer_name,pincode\n");
            for (OrderDto o : orders) {
                csv.append(o.getId()).append(",")
                        .append(SandboxUtils.nonNullOrEmpty(o.getChannelOrderId())).append(",")
                        .append(SandboxUtils.nonNullOrEmpty(o.getStatus())).append(",")
                        .append(SandboxUtils.nonNullOrEmpty(o.getPaymentMethod())).append(",")
                        .append(o.getTotal()).append(",")
                        .append(SandboxUtils.nonNullOrEmpty(o.getShippingCustomerName())).append(",")
                        .append(SandboxUtils.nonNullOrEmpty(o.getShippingPincode())).append("\n");
            }
            return csv.toString();
        }
        if ("blocked-pincodes".equalsIgnoreCase(type)) {
            Long companyId = SandboxUtils.parseFlexibleLong(id, 25149L);
            StringBuilder csv = new StringBuilder("pincode\n");
            for (BlockedPincodeDto bp : courierFacade.findAllBlockedPincodes(companyId)) {
                csv.append(bp.getPincode()).append("\n");
            }
            return csv.toString();
        }
        if ("listings-mapped".equalsIgnoreCase(type) || "listings-unmapped".equalsIgnoreCase(type)) {
            Long companyId = SandboxUtils.parseFlexibleLong(id, 25149L);
            boolean mapped = "listings-mapped".equalsIgnoreCase(type);
            StringBuilder csv = new StringBuilder("listing_id,title,sku,channel_sku,price,inventory,mapped\n");
            for (ListingDto l : listingFacade.findByCompanyIdAndMapped(companyId, mapped)) {
                csv.append(l.getId()).append(",").append(l.getTitle()).append(",").append(l.getSku()).append(",")
                        .append(l.getChannelSku()).append(",").append(l.getPrice()).append(",")
                        .append(l.getInventory()).append(",").append(l.isMapped()).append("\n");
            }
            return csv.toString();
        }
        if ("listings-sample".equalsIgnoreCase(type)) {
            return "channel_id,channel_product_id,channel_sku,master_sku,title,price\n"
                    + "1,CH-PROD-1001,CH-DEMO-SKU-001,SR-DEMO-SKU-001,Woodmistri Demo T-Shirt,599.00\n";
        }
        return "<html><body><h2>Shiprocket Sandbox Document: " + type.toUpperCase()
                + "</h2><p>Reference ID: " + id + "</p><p>Generated at: " + SandboxUtils.formatSqlNow() + "</p></body></html>";
    }
}
