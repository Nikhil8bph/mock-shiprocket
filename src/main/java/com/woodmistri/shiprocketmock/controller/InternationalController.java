package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.InternationalResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.InternationalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class InternationalController implements InternationalResource {

    private final InternationalService internationalService;

    @Override
    public ResponseEntity<InternationalKycResponse> submitKyc(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody InternationalKycRequest request) {
        return ResponseEntity.ok(internationalService.submitKyc(principal, request));
    }

    @Override
    public ResponseEntity<AddBankDetailsResponse> addBankDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AddBankDetailsRequest request) {
        return ResponseEntity.ok(internationalService.addBankDetails(principal, request));
    }

    @Override
    public ResponseEntity<OrderCreateResponse> createInternationalOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(internationalService.createInternationalOrder(principal, request));
    }

    @Override
    public ResponseEntity<OrderUpdateResponse> updateInternationalOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(internationalService.updateInternationalOrder(principal, request));
    }

    @Override
    public ResponseEntity<InternationalWrapperResponse> internationalWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(internationalService.internationalWrapper(principal, request));
    }

    @Override
    public ResponseEntity<ServiceabilityResponse> internationalServiceability(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Integer cod,
            @RequestParam(name = "delivery_country", required = false) String deliveryCountry,
            @RequestParam(name = "order_id", required = false) Long orderId,
            @RequestParam(name = "pickup_postcode", required = false) String pickupPostcode) {
        return ResponseEntity.ok(internationalServiceabilityCall(principal, weight, cod, deliveryCountry, orderId, pickupPostcode));
    }

    private ServiceabilityResponse internationalServiceabilityCall(
            AuthUserPrincipal principal,
            Double weight,
            Integer cod,
            String deliveryCountry,
            Long orderId,
            String pickupPostcode) {
        return internationalService.internationalServiceability(principal, weight, cod, deliveryCountry, orderId, pickupPostcode);
    }

    @Override
    public ResponseEntity<AssignAwbResponse> assignInternationalAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AssignAwbRequest request) {
        return ResponseEntity.ok(internationalService.assignInternationalAwb(principal, request));
    }

    @Override
    public ResponseEntity<GenerateManifestResponse> generateInternationalManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateManifestRequest request) {
        return ResponseEntity.ok(internationalService.generateInternationalManifest(principal, request));
    }

    @Override
    public ResponseEntity<InternationalTrackingResponse> trackInternationalOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(internationalService.trackInternationalOrders(principal));
    }
}
