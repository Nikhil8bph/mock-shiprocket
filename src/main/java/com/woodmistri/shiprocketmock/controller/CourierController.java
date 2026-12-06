package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.AssignAwbRequest;
import com.woodmistri.shiprocketmock.dtos.request.BlockedPincodeUploadRequest;
import com.woodmistri.shiprocketmock.dtos.request.PickupRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.CourierResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.CourierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
public class CourierController implements CourierResource {

    private final CourierService courierService;

    @Override
    public ResponseEntity<AssignAwbResponse> assignAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AssignAwbRequest request) {
        return ResponseEntity.ok(courierService.assignAwb(principal, request, false));
    }

    @Override
    public ResponseEntity<CourierListResponse> listCouriers(@RequestParam(required = false) String type) {
        return ResponseEntity.ok(courierService.listCouriers(type));
    }

    @Override
    public ResponseEntity<Object> checkServiceability(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(name = "pickup_postcode", required = false) String pickupPostcode,
            @RequestParam(name = "delivery_postcode", required = false) String deliveryPostcode,
            @RequestParam(name = "order_id", required = false) Long orderId,
            @RequestParam(required = false) Integer cod,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Double length,
            @RequestParam(required = false) Double breadth,
            @RequestParam(required = false) Double height,
            @RequestParam(name = "declared_value", required = false) BigDecimal declaredValue,
            @RequestParam(required = false) String mode,
            @RequestParam(name = "is_return", required = false) Integer isReturn,
            @RequestParam(name = "couriers_type", required = false) Integer couriersType,
            @RequestParam(name = "only_local", required = false) Integer onlyLocal,
            @RequestParam(name = "qc_check", required = false) Integer qcCheck,
            @RequestParam(name = "is_new_hyperlocal", required = false) Integer isNewHyperlocal,
            @RequestParam(name = "lat_from", required = false) String latFrom,
            @RequestParam(name = "long_from", required = false) String longFrom,
            @RequestParam(name = "lat_to", required = false) String latTo,
            @RequestParam(name = "long_to", required = false) String longTo) {
        return ResponseEntity.ok(courierService.checkServiceability(
                principal, pickupPostcode, deliveryPostcode, orderId, cod, weight,
                length, breadth, height, declaredValue, mode, isReturn,
                couriersType, onlyLocal, qcCheck, isNewHyperlocal, latFrom, longFrom, latTo, longTo));
    }

    @Override
    public ResponseEntity<PickupGenerateResponse> generatePickup(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody PickupRequest request) {
        return ResponseEntity.ok(courierService.generatePickup(principal, request));
    }

    @Override
    public ResponseEntity<MessageResponse> uploadBlockedPincodes(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody BlockedPincodeUploadRequest request) {
        return ResponseEntity.ok(courierService.uploadBlockedPincodes(principal, request));
    }

    @Override
    public ResponseEntity<Object> getBlockedPincodes(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(name = "is_download", required = false) Integer isDownload,
            @RequestParam(required = false) String search,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(name = "current_page", required = false) Integer currentPage) {
        return ResponseEntity.ok(courierService.getBlockedPincodes(principal, isDownload, search, perPage, currentPage));
    }
}
