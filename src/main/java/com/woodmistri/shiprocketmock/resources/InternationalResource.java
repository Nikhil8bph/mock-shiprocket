package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "International", description = "International KYC, bank details, cross-border orders, serviceability, AWB, manifest, and tracking")
public interface InternationalResource {

    @Operation(summary = "International KYC")
    @PostMapping("/v1/external/international/settings/international_kyc")
    ResponseEntity<InternationalKycResponse> submitKyc(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody InternationalKycRequest request);

    @Operation(summary = "Add Bank Details")
    @PostMapping("/v1/external/international/settings/add-bank-details")
    ResponseEntity<AddBankDetailsResponse> addBankDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AddBankDetailsRequest request);

    @Operation(summary = "Create International Order")
    @PostMapping("/v1/external/international/orders/create/adhoc")
    ResponseEntity<OrderCreateResponse> createInternationalOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "Update International Order")
    @PostMapping("/v1/external/international/orders/update/adhoc")
    ResponseEntity<OrderUpdateResponse> updateInternationalOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "International Wrapper API")
    @PostMapping("/v1/external/international/shipments/create/forward-shipment")
    ResponseEntity<InternationalWrapperResponse> internationalWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "International Serviceability")
    @GetMapping("/v1/external/international/courier/serviceability")
    ResponseEntity<ServiceabilityResponse> internationalServiceability(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Integer cod,
            @RequestParam(name = "delivery_country", required = false) String deliveryCountry,
            @RequestParam(name = "order_id", required = false) Long orderId,
            @RequestParam(name = "pickup_postcode", required = false) String pickupPostcode);

    @Operation(summary = "International AWB Assignment")
    @PostMapping("/v1/external/international/courier/assign/awb")
    ResponseEntity<AssignAwbResponse> assignInternationalAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AssignAwbRequest request);

    @Operation(summary = "International Manifest Generation")
    @PostMapping("/v1/external/international/manifests/generate")
    ResponseEntity<GenerateManifestResponse> generateInternationalManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateManifestRequest request);

    @Operation(summary = "International Tracking")
    @GetMapping("/v1/external/international/orders/track")
    ResponseEntity<InternationalTrackingResponse> trackInternationalOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal);
}
